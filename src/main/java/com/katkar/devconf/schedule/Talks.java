package com.katkar.devconf.schedule;

import com.katkar.devconf.conference.Conference;
import com.katkar.devconf.speaker.Speaker;
import com.katkar.devconf.submission.Submission;
import com.katkar.devconf.submission.Track;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * A single talk on the schedule, with when and where it happens.
 */
@Service
public class Talks {

	private static final DateTimeFormatter ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mmXXX");

	private final Program program;

	Talks(Program program) {
		this.program = program;
	}

	/** Empty unless the talk is on the schedule. Talks still in review aren't public. */
	Optional<TalkDetail> talk(Conference conference, Long id) {
		ZoneId zone = conference.zone();
		List<ScheduledTalk> talks = program.talks(conference);
		return talks.stream().filter(t -> t.submission().id().equals(id)).findFirst().map(talk -> {
			var session = talk.session();
			List<AlsoNow> alsoNow = talks.stream()
				.filter(t -> t != talk && t.session().startsAt().equals(session.startsAt()))
				.map(t -> new AlsoNow(t.submission().id(), t.submission().title(), t.speaker().name(),
						t.submission().track(), t.session().room()))
				.toList();
			return new TalkDetail(conference.id(), talk.submission(), talk.speaker(),
					Times.day(session.startsAt(), zone), Times.range(session.startsAt(), session.endsAt(), zone),
					session.startsAt().atZone(zone).toLocalDate().toString(), ISO.format(session.startsAt().atZone(zone)),
					session.room(), alsoNow);
		});
	}

	public record TalkDetail(Long conferenceId, Submission submission, Speaker speaker, String day, String time,
			String date, String startsAt, String room, List<AlsoNow> alsoNow) {
	}

	/** Another talk that starts at the same time, in a different room. */
	public record AlsoNow(Long id, String title, String speaker, Track track, String room) {
	}

}
