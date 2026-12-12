package com.katkar.devconf.security;

import com.katkar.devconf.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class SecurityTests {

	@Autowired
	MockMvcTester mvc;

	@Test
	void thePublicSiteIsOpenToEveryone() {
		for (String page : new String[] { "/", "/schedule", "/speakers", "/css/vegacon.css" }) {
			assertThat(mvc.get().uri(page)).as(page).hasStatusOk();
		}
		assertThat(mvc.get().uri("/api/schedule")).hasStatusOk();
	}

	@Test
	void everythingElseAsksYouToLogIn() {
		assertThat(mvc.get().uri("/cfp")).hasStatus3xxRedirection().hasRedirectedUrl("/login");
		assertThat(mvc.get().uri("/my/submissions")).hasStatus3xxRedirection();
		assertThat(mvc.get().uri("/organizer")).hasStatus3xxRedirection();
		assertThat(mvc.get().uri("/some/page/nobody/opened")).hasStatus3xxRedirection();
	}

	@Test
	void speakersAndOrganizersCanUseTheCallForPapers() {
		assertThat(mvc.get().uri("/cfp").with(user("lenak").roles("SPEAKER"))).hasStatusOk();
		assertThat(mvc.get().uri("/cfp").with(user("jordan").roles("ATTENDEE"))).hasStatus(HttpStatus.FORBIDDEN);
		// The organizer can do everything a speaker can, as Dan's speaker profile
		assertThat(mvc.get().uri("/cfp").with(user("dvega").roles("ORGANIZER"))).hasStatusOk()
			.bodyText()
			.contains("danvega");
	}

	@Test
	void onlyOrganizersGetIntoTheOrganizerArea() {
		assertThat(mvc.get().uri("/organizer").with(user("lenak").roles("SPEAKER")))
			.hasStatus(HttpStatus.FORBIDDEN);
		assertThat(mvc.get().uri("/organizer").with(user("dvega").roles("ORGANIZER"))).hasStatusOk();
	}

	@Test
	void aPostWithoutACsrfTokenIsRejected() {
		assertThat(mvc.post().uri("/cfp").with(user("lenak").roles("SPEAKER")).param("title", "x"))
			.hasStatus(HttpStatus.FORBIDDEN);
	}

	@Test
	void theLoginPageIsOursAndOpenToEveryone() {
		assertThat(mvc.get().uri("/login")).hasStatusOk()
			.bodyText()
			.contains("Log in", "Demo logins", "lenak", "name=\"_csrf\"");
		assertThat(mvc.get().uri("/login").param("error", "")).hasStatusOk()
			.bodyText()
			.contains("That username and password don't match");
	}

	@Test
	void attendeesAndOrganizersGetTheTicketsPage() {
		assertThat(mvc.get().uri("/tickets")).hasStatus3xxRedirection().hasRedirectedUrl("/login");
		assertThat(mvc.get().uri("/tickets").with(user("jordan").roles("ATTENDEE"))).hasStatusOk()
			.bodyText()
			.contains("There's no ticket to buy", "Thanks for stopping by, jordan", "https://www.youtube.com/@danvega",
					"https://github.com/danvega/vegacon", "https://docs.spring.io/spring-boot/");
		assertThat(mvc.get().uri("/tickets").with(user("lenak").roles("SPEAKER")))
			.hasStatus(HttpStatus.FORBIDDEN);
		assertThat(mvc.get().uri("/tickets").with(user("dvega").roles("ORGANIZER"))).hasStatusOk();
	}

	@Test
	void theNavShowsWhoIsLoggedIn() {
		assertThat(mvc.get().uri("/")).bodyText().contains("href=\"/login\"", "Get a ticket");
		assertThat(mvc.get().uri("/").with(user("jordan").roles("ATTENDEE"))).bodyText()
			.contains("jordan", "action=\"/logout\"")
			.doesNotContain("Get a ticket</a>");
	}

	@Test
	void theNavIsTheSameOnEveryPage() {
		// Before, only the speaker pages showed the avatar and "My submissions", so the nav jumped
		for (String page : new String[] { "/", "/schedule", "/speakers", "/cfp", "/my/submissions", "/organizer" }) {
			assertThat(mvc.get().uri(page).with(user("dvega").roles("ORGANIZER"))).as(page)
				.bodyText()
				.contains("/images/speakers/dan-vega.jpg", ">Dashboard<", ">My submissions<", "Log out");
		}
	}

	@Test
	void theDemoUsersCanLogIn() {
		// The organizer lands on their dashboard, everyone else on the home page
		assertThat(mvc.perform(formLogin().user("dvega").password("dvega"))).hasStatus3xxRedirection()
			.hasRedirectedUrl("/organizer");
		assertThat(mvc.perform(formLogin().user("lenak").password("lenak"))).hasRedirectedUrl("/");
		assertThat(mvc.perform(formLogin().user("jordan").password("jordan"))).hasRedirectedUrl("/");
		assertThat(mvc.perform(formLogin().user("dvega").password("wrong"))).hasRedirectedUrl("/login?error");
	}

}
