package com.katkar.devconf.organizer;

import com.katkar.devconf.TestcontainersConfiguration;
import com.katkar.devconf.submission.Status;
import com.katkar.devconf.submission.Submission;
import com.katkar.devconf.submission.SubmissionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class OrganizerDashboardTests {

	@Autowired
	MockMvcTester mvc;

	@Autowired
	SubmissionRepository submissions;

	@Test
	void dashboardShowsTheCountsAndTheTalksToDecide() {
		assertThat(mvc.get().uri("/organizer").with(organizer())).hasStatusOk()
			.bodyText()
			.contains("Dashboard", "Need a decision", "Needs a decision",
					"Testing Spring Boot 4 apps with Testcontainers", "Maren Albrecht", "Pattern matching puzzlers",
					"Event sourcing with Spring Data JDBC", "Accept", "Reject")
			// Talks that already have a decision don't show up to decide
			.doesNotContain("Kotlin for Java teams");
	}

	@Test
	void acceptingATalkRecordsTheDecision() {
		Submission talk = talk("Pattern matching puzzlers");
		assertThat(mvc.post().uri("/organizer/submissions/{id}/accept", talk.id()).with(organizer()).with(csrf()))
			.hasStatus3xxRedirection()
			.hasRedirectedUrl("/organizer")
			.flash().containsEntry("decided", "Accepted: Pattern matching puzzlers");
		assertThat(submissions.findById(talk.id()).orElseThrow().status()).isEqualTo(Status.ACCEPTED);
	}

	@Test
	void rejectingATalkRecordsTheDecision() {
		Submission talk = talk("Event sourcing with Spring Data JDBC");
		assertThat(mvc.post().uri("/organizer/submissions/{id}/reject", talk.id()).with(organizer()).with(csrf()))
			.hasStatus3xxRedirection();
		assertThat(submissions.findById(talk.id()).orElseThrow().status()).isEqualTo(Status.REJECTED);
	}

	@Test
	void aTalkWithADecisionCannotBeDecidedAgain() {
		Submission rejected = talk("Kotlin for Java teams");
		assertThat(mvc.post().uri("/organizer/submissions/{id}/accept", rejected.id()).with(organizer()).with(csrf()))
			.hasStatus(HttpStatus.CONFLICT);
		assertThat(submissions.findById(rejected.id()).orElseThrow().status()).isEqualTo(Status.REJECTED);
	}

	@Test
	void speakersCannotDecide() {
		Submission talk = talk("Pattern matching puzzlers");
		assertThat(mvc.post()
			.uri("/organizer/submissions/{id}/accept", talk.id())
			.with(user("lenak").roles("SPEAKER"))
			.with(csrf())).hasStatus(HttpStatus.FORBIDDEN);
		assertThat(submissions.findById(talk.id()).orElseThrow().status()).isEqualTo(Status.SUBMITTED);
	}

	private static RequestPostProcessor organizer() {
		return user("dvega").roles("ORGANIZER");
	}

	private Submission talk(String title) {
		return submissions.findAll().stream().filter(s -> s.title().equals(title)).findFirst().orElseThrow();
	}

}
