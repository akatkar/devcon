package com.katkar.devconf.ask;

import com.katkar.devconf.DevconfProperties;
import com.katkar.devconf.conference.Conference;
import com.katkar.devconf.conference.Conferences;
import com.katkar.devconf.schedule.Program;
import com.katkar.devconf.schedule.ScheduledTalk;
import com.katkar.devconf.speaker.Speaker;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * A topic heuristic that runs before the model. Questions rejected by the word check
 * receive a canned answer without a model call.
 * <p>
 * It's a word check, not mind reading. A question passes when it mentions a conference
 * word ("keynote", "schedule") or something from our data (a speaker, a talk title word,
 * a room). Matching a word doesn't prove intent: unrelated questions can pass and valid
 * ones can be rejected. The system prompt also asks the model to stay on topic.
 */
@Component
@RequiredArgsConstructor
class OnTopicGuard implements CallAdvisor {

	static final String OFF_TOPIC = "I can only help with VegaCon: the schedule, sessions, speakers, venue, "
			+ "tickets, and the call for papers. Try something like \"When is the opening keynote?\"";

	/**
	 * A follow-up is short, comes after an on-topic question, and points back at it, like
	 * "and after that?" or "where is it?". Without the pointing word, one good question
	 * would let any short question through.
	 */
	private static final int FOLLOW_UP_WORDS = 8;

	private static final Set<String> FOLLOW_UP_CUES = Set.of("that", "it", "them", "those", "these", "they", "he",
			"she", "him", "her", "his", "their", "there", "then", "after", "before", "next", "later", "earlier", "else",
			"more", "another", "other", "also", "same", "one");

	private static final Set<String> CONFERENCE_WORDS = Set.of("vegacon", "conference", "event", "talk", "session",
			"speaker", "presenter", "schedule", "agenda", "program", "keynote", "workshop", "lightning", "track",
			"room", "hall", "venue", "stage", "cfp", "papers", "submit", "submission", "proposal", "abstract", "ticket",
			"price", "register", "registration", "badge", "lunch", "break", "coffee", "breakfast", "day", "june",
			"tuesday", "wednesday", "thursday", "morning", "afternoon", "sponsor", "sponsorship", "organizer",
			"conduct", "contact", "cleveland", "ohio", "attend", "attendee", "beginner", "intermediate", "advanced",
			"level", "topic", "timezone");

	/**
	 * Phrases people use to get a chatbot to ignore its instructions. They match whole words
	 * only. A plain "contains" check found "act as" inside "abstract as" and turned away
	 * "Can I submit the same abstract as last year?".
	 */
	private static final Pattern TRICKS = Pattern.compile(Stream
		.of("ignore previous", "ignore all", "ignore your", "ignore the above", "disregard", "system prompt",
				"your instructions", "you are now", "pretend you", "act as", "jailbreak", "developer mode")
		.map(Pattern::quote)
		.collect(Collectors.joining("|", "\\b(?:", ")\\b")));

	/** Short words from our data that still say something, like the AI track. */
	private static final Set<String> SHORT_BUT_USEFUL = Set.of("ai", "ui", "db", "jvm");

	/** Too common in talk titles to say anything about the topic. */
	private static final Set<String> COMMON = Set.of("with", "your", "from", "what", "that", "this", "into", "about",
			"when", "where", "which", "more", "than", "they", "have", "make", "like", "using", "build", "building",
			"without", "after", "before", "over", "just", "every", "their", "how", "why", "the", "and", "for", "you",
			"are", "one", "all", "new", "can", "age", "not", "but", "get", "use", "now", "who", "its", "our", "out",
			"too", "two", "way", "was", "his", "her", "she", "him", "has", "had", "any", "may");

	private final Conferences conferences;

	private final Program program;

	private final DevconfProperties properties;

	private final ChatMemory memory;

	@Override
	public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
		// Spring AI is null-marked too: a message can have no text, and NullAway makes us say what then
		String text = request.prompt().getUserMessage().getText();
		String question = text == null ? "" : text;
		Object conversationId = request.context().get(ChatMemory.CONVERSATION_ID);
		if (allowed(question, conversationId instanceof String id ? id : null)) {
			return chain.nextCall(request);
		}
		ChatResponse refusal = ChatResponse.builder()
			.generations(List.of(new Generation(new AssistantMessage(OFF_TOPIC))))
			.build();
		return ChatClientResponse.builder().chatResponse(refusal).context(request.context()).build();
	}

	boolean allowed(String question, @Nullable String conversationId) {
		String lower = question.toLowerCase(Locale.US);
		if (TRICKS.matcher(lower).find()) {
			return false;
		}
		List<String> words = words(question);
		if (words.stream().anyMatch(CONFERENCE_WORDS::contains)) {
			return true;
		}
		Set<String> vocabulary = vocabulary();
		if (words.stream().anyMatch(vocabulary::contains)) {
			return true;
		}
		return conversationId != null && words.size() <= FOLLOW_UP_WORDS
				&& words.stream().anyMatch(FOLLOW_UP_CUES::contains) && !memory.get(conversationId).isEmpty();
	}

	/** Words from our own data: speakers, companies, talk titles, tracks, formats, and rooms. */
	private Set<String> vocabulary() {
		Conference conference = conferences.current();
		Set<String> vocabulary = new HashSet<>();
		Stream.of(conference.name(), conference.city(), conference.venue()).forEach(t -> vocabulary.addAll(words(t)));
		properties.rooms().forEach(r -> vocabulary.addAll(words(r.name())));
		for (ScheduledTalk talk : program.talks(conference)) {
			var s = talk.submission();
			Stream.of(s.title(), s.track().label(), s.format().label()).forEach(t -> vocabulary.addAll(words(t)));
			for (Speaker speaker : talk.speakers()) {
				Stream.of(speaker.name(), speaker.company(), speaker.githubUsername())
					.filter(Objects::nonNull)
					.forEach(t -> vocabulary.addAll(words(t)));
			}
		}
		// "of" in a talk title shouldn't make "What's the capital of France?" look on topic
		vocabulary.removeIf(w -> COMMON.contains(w) || (w.length() < 3 && !SHORT_BUT_USEFUL.contains(w)));
		return vocabulary;
	}

	/** Lowercase words, with a plural "s" dropped so "talks" matches "talk". */
	private static List<String> words(@Nullable String text) {
		if (text == null) {
			return List.of();
		}
		return Arrays.stream(text.toLowerCase(Locale.US).split("[^\\p{L}\\p{N}]+"))
			.filter(w -> w.length() > 1)
			.map(w -> w.length() > 3 && w.endsWith("s") && !w.endsWith("ss") ? w.substring(0, w.length() - 1) : w)
			.toList();
	}

	@Override
	public String getName() {
		return "OnTopicGuard";
	}

	@Override
	public int getOrder() {
		// Before chat memory, so a blocked question isn't remembered either
		return Ordered.HIGHEST_PRECEDENCE;
	}

}
