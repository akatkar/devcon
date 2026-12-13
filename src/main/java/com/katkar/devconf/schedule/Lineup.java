package com.katkar.devconf.schedule;

import com.katkar.devconf.conference.Conference;
import com.katkar.devconf.speaker.Speaker;
import com.katkar.devconf.speaker.SpeakerRepository;
import com.katkar.devconf.submission.Format;
import com.katkar.devconf.submission.Submission;
import com.katkar.devconf.submission.Track;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The speakers on the schedule, each with the track of their first talk.
 */
@Service
@RequiredArgsConstructor
public class Lineup {

	private final Program program;
	private final SpeakerRepository speakers;

	public List<SpeakerCard> speakers(Conference conference) {
		Map<Long, SpeakerCard> cards = new LinkedHashMap<>();
		program.talks(conference).stream()
			.sorted(Comparator.comparing((ScheduledTalk t) -> t.submission().format() != Format.KEYNOTE))
			.forEach(t -> t.speakers().forEach(s -> cards.putIfAbsent(s.requireId(), new SpeakerCard(s, t.submission().track()))));
		return List.copyOf(cards.values());
	}

	/** The public lineup, ordered by name in the database. */
	public List<SpeakerCard> speakersByName(Conference conference) {
		var cards = speakers(conference).stream()
			.collect(Collectors.toMap(card -> card.speaker().requireId(), card -> card));
		if (cards.isEmpty()) {
			return List.of();
		}
		return speakers.findByIdInOrderByNameAsc(cards.keySet()).stream()
			.map(speaker -> Objects.requireNonNull(cards.get(speaker.requireId())))
			.toList();
	}

	/**
	 * One speaker and their talks on the schedule. Empty when the speaker has no
	 * scheduled talks, because talks still in review aren't public.
	 */
	public Optional<SpeakerProfile> speaker(Conference conference, Long speakerId) {
		ZoneId zone = conference.zone();
		List<ScheduledTalk> talks = program.talks(conference).stream()
			.filter(t -> t.speakers().stream().anyMatch(s -> s.requireId().equals(speakerId)))
			.toList();
		if (talks.isEmpty()) {
			return Optional.empty();
		}
		List<Talk> scheduled = talks.stream().map(t -> {
			var session = t.session();
			return new Talk(t.submission(), Times.day(session.startsAt(), zone),
					Times.range(session.startsAt(), session.endsAt(), zone), session.room(),
					session.startsAt().atZone(zone).toLocalDate().toString());
		}).toList();
		return Optional.of(new SpeakerProfile(talks.getFirst().speakers().stream().filter(s -> s.requireId().equals(speakerId)).findFirst().orElseThrow(), conference.name(), scheduled));
	}

	public record SpeakerCard(Speaker speaker, Track track) {
	}

	public record SpeakerProfile(Speaker speaker, String conferenceName, List<Talk> talks) {

		public List<Track> tracks() {
			return talks.stream().map(t -> t.submission().track()).distinct().toList();
		}

	}

	/** A scheduled talk, with its time already formatted for the conference's time zone. */
	public record Talk(Submission submission, String day, String time, String room, String date) {
	}

}
