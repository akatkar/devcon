package com.katkar.devconf.schedule;

import com.katkar.devconf.conference.Conference;
import com.katkar.devconf.speaker.Speaker;
import com.katkar.devconf.speaker.SpeakerRepository;
import com.katkar.devconf.submission.Submission;
import com.katkar.devconf.submission.SubmissionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * The talks that made it onto the schedule, in time order.
 */
@Service
public class Program {

	private final SessionRepository sessions;

	private final SubmissionRepository submissions;

	private final SpeakerRepository speakers;

	Program(SessionRepository sessions, SubmissionRepository submissions, SpeakerRepository speakers) {
		this.sessions = sessions;
		this.submissions = submissions;
		this.speakers = speakers;
	}

	public List<ScheduledTalk> talks(Conference conference) {
		// Three queries in all, one per table, no matter how many talks there are
		List<Session> scheduled = sessions.findByConferenceIdOrderByStartsAt(conference.requireId());
		Map<Long, Submission> talks = byId(submissions.findAllById(scheduled.stream().map(Session::submissionId).toList()),
				Submission::requireId);
		Map<Long, Speaker> people = byId(speakers.findAllById(talks.values().stream().map(Submission::speakerId).toList()),
				Speaker::requireId);

		return scheduled.stream().map(session -> {
			// Foreign keys make these lookups safe, but the compiler can't see the database.
			Submission talk = talks.get(session.submissionId());
			if (talk == null) {
				throw new IllegalStateException("A session points at talk " + session.submissionId() + ", which doesn't exist");
			}
			Speaker speaker = people.get(talk.speakerId());
			if (speaker == null) {
				throw new IllegalStateException("Talk " + talk.id() + " points at speaker " + talk.speakerId() + ", who doesn't exist");
			}
			return new ScheduledTalk(session, talk, speaker);
		}).toList();
	}

	private static <T> Map<Long, T> byId(List<T> items, Function<T, Long> id) {
		return items.stream().collect(Collectors.toMap(id, Function.identity()));
	}

}
