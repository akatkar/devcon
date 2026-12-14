package com.katkar.devconf.ask;

import com.katkar.devconf.DevconfProperties;
import com.katkar.devconf.conference.Conference;
import com.katkar.devconf.conference.Conferences;
import com.katkar.devconf.schedule.Lineup;
import com.katkar.devconf.schedule.Program;
import com.katkar.devconf.schedule.ScheduleBreakRepository;
import com.katkar.devconf.schedule.ScheduledTalk;
import com.katkar.devconf.speaker.Speaker;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * What Ask VegaCon can look up. Each {@code @Tool} method is a function the model may call
 * while it works out an answer. The model never sees the database, only what these return.
 */
@Component
@RequiredArgsConstructor
class ConferenceGuide {

	private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.US);
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.US);

	private final Conferences conferences;
	private final Program program;
	private final Lineup lineup;
	private final ScheduleBreakRepository breaks;
	private final DevconfProperties properties;
	private final Clock clock;

	@Tool(description = "Facts about VegaCon: dates, city, venue, time zone, rooms, tickets, "
			+ "and the call for papers (when it opens and closes, and whether it's open today)")
	ConferenceFacts conference() {
		Conference conference = conferences.current();
		ZoneId zone = conference.zone();
		Instant now = clock.instant();
		return new ConferenceFacts(conference.name(), conference.city(), conference.venue(), conference.timeZone(),
				DAY.format(conference.startsOn()), DAY.format(conference.endsOn()),
				"The first day is for full-day workshops. Talks run on the other days, 9:00 AM to 5:00 PM.",
				properties.rooms().stream().map(r -> r.name() + " (" + r.seatsLabel() + ")").toList(),
				dateTime(conference.cfpOpensAt(), zone), dateTime(conference.cfpClosesAt(), zone),
				conference.cfp(now).name(), properties.cfp().maxSubmissionsPerSpeaker(),
				"VegaCon is a fictional conference, built for the Spring Boot 4 Crash Course. There are no real tickets.",
				DAY.format(now.atZone(zone)));
	}

	@Tool(description = "Every session and break on one day of VegaCon, in order. Times are in the conference time zone.")
	DaySchedule schedule(@ToolParam(description = "The day as yyyy-MM-dd, for example 2027-06-09") String date) {
		Conference conference = conferences.current();
		ZoneId zone = conference.zone();
		LocalDate day;
		try {
			day = LocalDate.parse(date);
		}
		catch (DateTimeParseException ex) {
			return new DaySchedule(date, "Use a date like 2027-06-09.", List.of(), List.of());
		}
		if (day.isBefore(conference.startsOn()) || day.isAfter(conference.endsOn())) {
			return new DaySchedule(date, "That isn't a day of " + conference.name() + ".", List.of(), List.of());
		}
		List<Session> sessions = program.talks(conference)
			.stream()
			.filter(t -> t.session().startsAt().atZone(zone).toLocalDate().equals(day))
			.map(t -> session(t, zone))
			.toList();
		List<String> pauses = breaks.findByConferenceIdOrderByStartsAt(conference.requireId())
			.stream()
			.filter(b -> b.startsAt().atZone(zone).toLocalDate().equals(day))
			.map(b -> time(b.startsAt(), zone) + " to " + time(b.endsAt(), zone) + ": " + b.label())
			.toList();
		return new DaySchedule(DAY.format(day), null, sessions, pauses);
	}

	@Tool(description = "Find sessions by topic. Matches words in the title, abstract, track, format, level, or speaker names.")
	List<Session> findSessions(@ToolParam(description = "A topic or a few words, for example 'virtual threads'") String query) {
		Conference conference = conferences.current();
		List<String> words = words(query);
		return program.talks(conference)
			.stream()
			.filter(t -> matches(words, t.submission().title(), t.submission().description(),
					t.submission().track().label(), t.submission().format().label(), t.submission().level().label(),
					t.speakerNames()))
			.map(t -> session(t, conference.zone()))
			.toList();
	}

	@Tool(description = "Find speakers by name, company, or GitHub username. Returns their bio and their sessions.")
	List<SpeakerInfo> findSpeakers(@ToolParam(description = "A name or part of one, for example 'Lena'") String name) {
		Conference conference = conferences.current();
		List<String> words = words(name);
		return lineup.speakers(conference)
			.stream()
			.map(Lineup.SpeakerCard::speaker)
			.filter(s -> matches(words, s.name(), s.company(), s.githubUsername()))
			.flatMap(s -> lineup.speaker(conference, s.requireId()).stream())
			.map(profile -> {
				Speaker s = profile.speaker();
				return new SpeakerInfo(s.name(), s.headline(), s.bio(), "/speakers/" + s.requireId(),
						profile.talks()
							.stream()
							.map(t -> t.submission().title() + ", " + t.day() + ", " + t.time() + ", " + t.room()
									+ " (/talks/" + t.submission().requireId() + ")")
							.toList());
			})
			.toList();
	}

	private static Session session(ScheduledTalk talk, ZoneId zone) {
		var s = talk.submission();
		return new Session(s.title(), talk.speakerNames(), DAY.format(talk.session().startsAt().atZone(zone)),
				time(talk.session().startsAt(), zone) + " to " + time(talk.session().endsAt(), zone),
				talk.session().room(), s.track().label(), s.format().label(), s.level().label(), s.description(),
				"/talks/" + s.requireId());
	}

	private static List<String> words(String text) {
		return Arrays.stream(text.toLowerCase(Locale.US).split("\\W+")).filter(w -> !w.isBlank()).toList();
	}

	/** Every word shows up somewhere in the fields. */
	private static boolean matches(List<String> words, @Nullable String... fields) {
		String haystack = String.join(" ",
				Stream.of(fields).map(f -> f == null ? "" : f.toLowerCase(Locale.US)).toList());
		return !words.isEmpty() && words.stream().allMatch(haystack::contains);
	}

	private static String time(Instant instant, ZoneId zone) {
		return TIME.format(instant.atZone(zone));
	}

	private static String dateTime(Instant instant, ZoneId zone) {
		return DAY.format(instant.atZone(zone)) + " at " + time(instant, zone);
	}

	record ConferenceFacts(String name, String city, String venue, String timeZone, String startsOn, String endsOn,
			String format, List<String> rooms, String cfpOpens, String cfpCloses, String cfpToday,
			int maxTalksPerSpeaker, String tickets, String today) {
	}

	record DaySchedule(String day, @Nullable String problem, List<Session> sessions, List<String> breaks) {
	}

	record Session(String title, String speakers, String day, String time, String room, String track, String format,
			String level, String summary, String link) {
	}

	record SpeakerInfo(String name, String headline, @Nullable String bio, String link, List<String> sessions) {
	}

}
