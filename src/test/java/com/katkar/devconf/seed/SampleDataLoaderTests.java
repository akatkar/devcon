package com.katkar.devconf.seed;

import com.katkar.devconf.TestcontainersConfiguration;
import com.katkar.devconf.conference.ConferenceRepository;
import com.katkar.devconf.schedule.CoSpeakerRepository;
import com.katkar.devconf.schedule.ScheduleBreakRepository;
import com.katkar.devconf.schedule.SessionRepository;
import com.katkar.devconf.speaker.SpeakerRepository;
import com.katkar.devconf.submission.SubmissionRepository;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SampleDataLoaderTests {

	@Autowired
	SampleDataLoader loader;

	@Autowired
	JsonMapper jsonMapper;

	@Autowired
	Validator validator;

	@Autowired
	ConferenceRepository conferences;

	@Autowired
	SpeakerRepository speakers;

	@Autowired
	SubmissionRepository submissions;

	@Autowired
	SessionRepository sessions;

	@Autowired
	ScheduleBreakRepository breaks;

	@Autowired
    CoSpeakerRepository coSpeakers;

	@Test
	void loadsDevCon2027OnStartup() {
		var conference = conferences.findFirstByOrderByStartsOnDesc().orElseThrow();
		assertThat(conference.city()).isEqualTo("Berlin");
		assertThat(conference.cfpClosesAt()).isEqualTo(Instant.parse("2027-02-15T22:59:00Z"));

		assertThat(speakers.count()).isEqualTo(35);
		assertThat(submissions.count()).isEqualTo(54);
		assertThat(sessions.count()).isEqualTo(39);
		assertThat(breaks.count()).isEqualTo(7);
		assertThat(speakers.findByGithubUsername("maren-albrecht").orElseThrow().avatarUrl())
				.isEqualTo("/images/speakers/maren-albrecht.jpg");

		// The opening keynote is at 9:00 AM in Berlin (CEST).
		assertThat(sessions.findAll()).anySatisfy(s -> {
			assertThat(s.room()).isEqualTo("Main Hall");
			assertThat(s.startsAt()).isEqualTo(Instant.parse("2027-06-09T07:00:00Z"));
		});
	}

	@Test
	void loadingTwiceDoesNotDuplicateAnything() throws Exception {
		loader.run();
		assertThat(speakers.count()).isEqualTo(35);
	}

	@Test
	@Transactional
	void aTalkWithoutATitleFailsValidationBeforeAnythingIsSaved(@TempDir Path dir) throws Exception {
		emptyDatabase();
		String json = new ClassPathResource("data/devconf-2027.json").getContentAsString(StandardCharsets.UTF_8)
				.replaceFirst("\"title\": \"What's actually new in Spring Boot 4\"", "\"title\": \"\"");
		Path file = Files.writeString(dir.resolve("devconf-2027.json"), json);
		var loader = new SampleDataLoader(jsonMapper, validator, new FileSystemResource(file), conferences, speakers,
				submissions, sessions, breaks, coSpeakers);

		assertThatExceptionOfType(ConstraintViolationException.class).isThrownBy(loader::run)
				.withMessageContaining("devconf-2027.json has problems")
				.satisfies(ex -> assertThat(ex.getConstraintViolations())
						.anySatisfy(v -> assertThat(v.getPropertyPath().toString()).endsWith("title")));
		assertThat(conferences.count()).isZero();
	}

	private void emptyDatabase() {
		sessions.deleteAll();
		breaks.deleteAll();
		submissions.deleteAll();
		speakers.deleteAll();
		conferences.deleteAll();
	}

	@Test
	@Transactional
	void aTypoInASpeakerNameFailsWithAClearMessage(@TempDir Path dir) throws Exception {
		// Start from an empty database. The transaction rolls all of this back.
		sessions.deleteAll();
		breaks.deleteAll();
		submissions.deleteAll();
		speakers.deleteAll();
		conferences.deleteAll();

		String json = new ClassPathResource("data/devconf-2027.json").getContentAsString(StandardCharsets.UTF_8)
				.replaceFirst("\"speaker\": \"jonas-devries\"", "\"speaker\": \"jonas-devris\"");
		Path file = Files.writeString(dir.resolve("devconf-2027.json"), json);
		var typo = new SampleDataLoader(jsonMapper, validator, new FileSystemResource(file), conferences, speakers, submissions,
				sessions, breaks, coSpeakers);

		assertThatIllegalStateException().isThrownBy(typo::run)
				.withMessage("Talk \"What's actually new in Spring Boot 4\" names speaker "
						+ "\"jonas-devris\", but devconf-2027.json has no speaker with that GitHub username");
	}

}
