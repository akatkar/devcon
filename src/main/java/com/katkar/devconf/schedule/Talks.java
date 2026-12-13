package com.katkar.devconf.schedule;

import com.katkar.devconf.DevconfProperties;
import com.katkar.devconf.conference.Conference;
import com.katkar.devconf.speaker.Speaker;
import com.katkar.devconf.submission.Submission;
import com.katkar.devconf.submission.Track;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * A single talk on the schedule, with when and where it happens.
 */
@Service
@RequiredArgsConstructor
public class Talks {

	private static final DateTimeFormatter ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mmXXX");

	private final Program program;
	private final DevconfProperties properties;

	/** Empty unless the talk is on the schedule. Talks still in review aren't public. */
	Optional<TalkDetail> talk(Conference conference, Long id) {
		ZoneId zone = conference.zone();
		List<ScheduledTalk> talks = program.talks(conference);
		return talks.stream().filter(t -> t.submission().requireId().equals(id)).findFirst().map(talk -> {
			var session = talk.session();
			List<AlsoNow> alsoNow = talks.stream()
				.filter(t -> t != talk && t.session().startsAt().equals(session.startsAt()))
				.map(t -> new AlsoNow(t.submission().requireId(), t.submission().title(), t.speaker().name(),
						t.submission().track(), t.session().room()))
				.toList();
			return new TalkDetail(conference.requireId(), talk.submission(), talk.speakers(),
					Times.day(session.startsAt(), zone), Times.range(session.startsAt(), session.endsAt(), zone),
					session.startsAt().atZone(zone).toLocalDate().toString(), ISO.format(session.startsAt().atZone(zone)),
					session.room(), seats(session.room()), alsoNow);
		});
	}

	private @Nullable String seats(String room) {
		return properties.rooms().stream()
				.filter(r -> r.name().equals(room))
				.findFirst()
				.map(DevconfProperties.Room::seatsLabel)
				.orElse(null);
	}

	public record TalkDetail(Long conferenceId, Submission submission, List<Speaker> speakers, String day, String time,
			String date, String startsAt, String room, @Nullable String seats, List<AlsoNow> alsoNow) {

		public TalkDetail {
			speakers = List.copyOf(speakers);
		}

		public Speaker speaker() {
			return speakers.getFirst();
		}

	}

	/** Another talk that starts at the same time, in a different room. */
	public record AlsoNow(Long id, String title, String speaker, Track track, String room) {
	}

}
