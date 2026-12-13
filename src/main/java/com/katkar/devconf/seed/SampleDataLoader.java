package com.katkar.devconf.seed;

import com.katkar.devconf.conference.Conference;
import com.katkar.devconf.conference.ConferenceRepository;
import com.katkar.devconf.schedule.*;
import com.katkar.devconf.speaker.Speaker;
import com.katkar.devconf.speaker.SpeakerRepository;
import com.katkar.devconf.submission.Submission;
import com.katkar.devconf.submission.SubmissionRepository;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.time.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads the DevCon 2027 sample data from JSON on startup, when the database is empty.
 */
@Slf4j
@Component
class SampleDataLoader implements CommandLineRunner {

	private final JsonMapper jsonMapper;
	private final Validator validator;
	private final Resource file;
	private final ConferenceRepository conferences;
	private final SpeakerRepository speakers;
	private final SubmissionRepository submissions;
	private final SessionRepository sessions;
	private final ScheduleBreakRepository breaks;
	private final CoSpeakerRepository coSpeakers;

	SampleDataLoader(JsonMapper jsonMapper, Validator validator,
			@Value("classpath:data/devconf-2027.json") Resource file, ConferenceRepository conferences,
			SpeakerRepository speakers, SubmissionRepository submissions, SessionRepository sessions,
			ScheduleBreakRepository breaks, CoSpeakerRepository coSpeakers) {
		this.jsonMapper = jsonMapper;
		this.validator = validator;
		this.file = file;
		this.conferences = conferences;
		this.speakers = speakers;
		this.submissions = submissions;
		this.sessions = sessions;
		this.breaks = breaks;
		this.coSpeakers = coSpeakers;
	}

	@Override
	@Transactional
	public void run(String... args) throws IOException {
		if (conferences.count() > 0) {
			log.info("Sample data already loaded, skipping {}", file.getFilename());
			return;
		}

		// The auto-configured JsonMapper already knows java.time. No modules to register.
		SampleData data = jsonMapper.readValue(file.getInputStream(), SampleData.class);

		// Check the file with the same Bean Validation annotations the app uses elsewhere,
		// before anything is saved. A missing title fails here, not halfway through the load.
		var violations = validator.validate(data);
		if (!violations.isEmpty()) {
			throw new ConstraintViolationException(file.getFilename() + " has problems", violations);
		}

		var c = data.conference();
		ZoneId zone = ZoneId.of(c.timeZone());
		Conference conference = conferences.save(new Conference(null, c.name(), c.city(), c.venue(), c.timeZone(),
				c.startsOn(), c.endsOn(), instant(c.cfpOpensAt(), zone), instant(c.cfpClosesAt(), zone)));

		Map<String, Speaker> byUsername = new HashMap<>();
		for (SampleData.SpeakerJson s : data.speakers()) {
			byUsername.put(s.githubUsername(), speakers.save(new Speaker(null, s.name(), s.email(), s.jobTitle(),
					s.company(), s.bio(), s.githubUsername(), s.avatarUrl())));
		}

		for (SampleData.TalkJson t : data.talks()) {
			// Map.get returns null for a username that isn't in the file. NullAway won't
			// compile a call on that result, so a typo gets a clear message instead of an NPE.
			Speaker speaker = byUsername.get(t.speaker());
			if (speaker == null) {
				throw new IllegalStateException("Talk \"%s\" names speaker \"%s\", but %s has no speaker with that GitHub username"
						.formatted(t.title(), t.speaker(), file.getFilename()));
			}
			Submission submission = submissions.save(new Submission(null, conference.requireId(), speaker.requireId(), t.title(),
					t.description(), t.level(), t.format(), t.track(), t.status(), instant(t.submittedAt(), zone)));

			// A co-speaker presents with the talk's owner
			var additional = t.coSpeakers();
			if (additional != null) {
				for (String username : additional.stream().distinct().toList()) {
					Speaker coSpeaker = byUsername.get(username);
					if (coSpeaker == null) {
						throw new IllegalStateException("Unknown co-speaker \"" + username + "\" on talk \"" + t.title() + "\"");
					}
					if (!coSpeaker.requireId().equals(speaker.requireId())) {
						coSpeakers.save(new CoSpeaker(null, submission.requireId(), coSpeaker.requireId()));
					}
				}
			}

			// Accepted talks have a room and a time slot
			var slot = t.session();
			if (slot != null) {
				sessions.save(new Session(null, conference.requireId(), submission.requireId(), slot.room(),
						instant(slot.day(), slot.starts(), zone), instant(slot.day(), slot.ends(), zone)));
			}
		}

		data.breaks().forEach(b -> breaks.save(new ScheduleBreak(null, conference.requireId(), b.label(),
				instant(b.day(), b.starts(), zone), instant(b.day(), b.ends(), zone))));

		log.info("Loaded {} with {} speakers and {} talks from {}", conference.name(), data.speakers().size(),
				data.talks().size(), file.getFilename());
	}

	private static Instant instant(LocalDateTime local, ZoneId zone) {
		return local.atZone(zone).toInstant();
	}

	private static Instant instant(LocalDate day, LocalTime time, ZoneId zone) {
		return instant(day.atTime(time), zone);
	}
}
