package com.katkar.devconf.ask;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

/**
 * The assistant. One {@link ChatClient} with a system prompt, the {@link ConferenceGuide}
 * tools, and chat memory, so a follow-up like "and after that?" makes sense.
 */
@Service
@Slf4j
class AskDevCon {

	static final String NO_KEY = "missing";

	private final ChatClient chat;
	private final ChatMemory memory;
	private final boolean hasKey;

	AskDevCon(ChatClient.Builder builder, ChatMemory memory, ConferenceGuide guide,
			  @Value("classpath:prompts/ask-devcon.md") Resource systemPrompt,
			  @Value("${spring.ai.openai.api-key}") String apiKey) {
		this.chat = builder.defaultSystem(systemPrompt)
			.defaultTools(guide)
			.defaultAdvisors(MessageChatMemoryAdvisor.builder(memory).build())
			.build();
		this.memory = memory;
		this.hasKey = !NO_KEY.equals(apiKey);
	}

	Answer ask(String conversationId, String question) {
		if (!hasKey) {
			return new Answer("Ask VegaCon isn't set up yet. Set OPENAI_API_KEY and restart the app.", false);
		}
		try {
			String answer = chat.prompt()
				.user(question)
				.advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
				.call()
				.content();
			return answer == null || answer.isBlank()
					? new Answer("I don't have an answer for that. Try asking another way.", true)
					: new Answer(answer.strip(), true);
		}
		catch (RuntimeException ex) {
			log.warn("Ask VegaCon couldn't answer: {}", ex.getMessage());
			return new Answer("I can't answer right now. Please try again in a minute.", false);
		}
	}

	/** Start over: the assistant forgets everything said in this conversation. */
	void forget(String conversationId) {
		memory.clear(conversationId);
	}

	/**
	 * @param text what to show the visitor
	 * @param answered false when the assistant is down or not set up
	 */
	record Answer(String text, boolean answered) {
	}

}
