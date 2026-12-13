package com.katkar.devconf.github;

import com.katkar.devconf.TestcontainersConfiguration;
import com.katkar.devconf.github.SyncResult.Mode;
import com.katkar.devconf.speaker.Speaker;
import com.katkar.devconf.speaker.SpeakerRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

/**
 * The refresh calls the fake GitHub over real HTTP, so the app runs on a real port. The
 * GitHub client reads its base URL when it starts, before a random port would be known,
 * so these tests pick a fixed one.
 */
@SpringBootTest(webEnvironment = WebEnvironment.DEFINED_PORT, properties = "server.port=18181")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class GitHubSyncTests {

	@Autowired
	GitHubSync sync;

	@Autowired
	FakeGitHubController fakeGitHub;

	@Autowired
	SpeakerRepository speakers;

	@Autowired
	MockMvcTester mvc;

	/** Speakers with a GitHub username. Counted, not hardcoded, so new speakers in the seed don't break these tests. */
	int onGitHub;

	@BeforeEach
	void countSpeakersOnGitHub() {
		onGitHub = (int) speakers.findAll().stream().filter(s -> s.githubUsername() != null).count();
	}

	@AfterEach
	void calmGitHubDown() {
		fakeGitHub.reset(Duration.ofMillis(100), 0);
	}

	@Test
	void virtualThreadsRefreshMuchFasterThanOneAtATime() {
		fakeGitHub.reset(Duration.ofMillis(100), 0);

		SyncResult oneAtATime = sync.refresh(Mode.ONE_AT_A_TIME);
		SyncResult virtual = sync.refresh(Mode.VIRTUAL_THREADS);

		assertThat(oneAtATime.speakers()).isEqualTo(onGitHub);
		assertThat(oneAtATime.failed()).isZero();
		assertThat(oneAtATime.peak()).isEqualTo(1);
		// One 100ms call per speaker, back to back
		assertThat(oneAtATime.took()).isGreaterThanOrEqualTo(Duration.ofMillis(onGitHub * 100L));

		assertThat(virtual.failed()).isZero();
		// Many calls at once, but never more than @ConcurrencyLimit allows
		assertThat(virtual.peak()).isBetween(2, 10);
		assertThat(virtual.took()).isLessThan(oneAtATime.took().dividedBy(2));
	}

	@Test
	void aFailedCallIsRetried() {
		// Every 2nd request fails. One at a time, that's each speaker after the first.
		fakeGitHub.reset(Duration.ofMillis(10), 2);

		SyncResult result = sync.refresh(Mode.ONE_AT_A_TIME);

		assertThat(result.retried()).isEqualTo(onGitHub - 1);
		assertThat(result.failed()).isZero();
	}

	@Test
	void aChangedProfileIsSaved() {
		Speaker maren = speakers.findByGithubUsername("maren-albrecht").orElseThrow();
		speakers.save(new Speaker(maren.id(), maren.name(), maren.email(), maren.jobTitle(), maren.company(),
				"An old bio", maren.githubUsername(), maren.avatarUrl()));
		fakeGitHub.reset(Duration.ofMillis(10), 0);

		SyncResult result = sync.refresh(Mode.VIRTUAL_THREADS);

		assertThat(result.updated()).isEqualTo(1);
		assertThat(speakers.findByGithubUsername("maren-albrecht").orElseThrow()).isEqualTo(maren);
	}

	@Test
	void theOrganizerRunsARefreshFromTheDashboard() {
		fakeGitHub.reset(Duration.ofMillis(10), 0);

		assertThat(mvc.post()
			.uri("/organizer/github/refresh")
			.param("mode", "VIRTUAL_THREADS")
			.with(user("dvega").roles("ORGANIZER"))
			.with(csrf())).hasStatus3xxRedirection().hasRedirectedUrl("/organizer").flash().containsKey("sync");
	}

	@Test
	void speakersCantRunARefresh() {
		assertThat(mvc.post()
			.uri("/organizer/github/refresh")
			.param("mode", "VIRTUAL_THREADS")
			.with(user("lenak").roles("SPEAKER"))
			.with(csrf())).hasStatus(403);
	}

}
