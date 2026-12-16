package com.katkar.devcon.security;

import com.katkar.devcon.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.mockito.ArgumentMatchers.anyString;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class SecurityTests {

	@Autowired
	MockMvcTester mvc;

	@Autowired
	MockMvc mockMvc;

	@MockitoBean
	SpiceDbAuthorizationService spiceDb;

	@BeforeEach
	void configureDemoPermissions() {
		given(spiceDb.hasAccess(anyString(), anyString())).willAnswer(invocation -> {
			String subject = invocation.getArgument(0);
			String route = invocation.getArgument(1);
			return switch (route) {
				case "home", "public", "authenticated" -> true;
				case "speaker" -> subject.equals("lenak") || subject.equals("dvega");
				case "organizer" -> subject.equals("dvega");
				case "attendee" -> subject.equals("jordan") || subject.equals("dvega");
				default -> false;
			};
		});
	}

	@Test
	void thePublicSiteIsOpenToEveryone() {
		for (String page : new String[] { "/", "/schedule", "/speakers", "/css/devcon.css" }) {
			assertThat(mvc.get().uri(page)).as(page).hasStatusOk();
		}
		assertThat(mvc.get().uri("/api/schedule")).hasStatusOk();
	}

	@Test
	void theRootLandingPageIsAllowedForAnAuthenticatedUserAfterASavedRequestRedirect() {
		assertThat(mvc.get().uri("/?continue").with(user("jordan").roles("ATTENDEE"))).hasStatusOk();
		then(spiceDb).should().hasAccess("jordan", "home");
	}

	@Test
	void staticResourcesAreAvailableWithoutAuthenticationOrASpiceDbCheck() {
		for (String asset : new String[] {
				"/images/brand/devcon-mark.svg", "/css/devcon.css", "/js/ask-devcon.js", "/favicon.svg" }) {
			assertThat(mvc.get().uri(asset)).as(asset).hasStatusOk();
		}
		assertThat(mvc.get().uri("/webjars/example/library.js")).hasStatus(HttpStatus.NOT_FOUND);
		assertThat(mvc.get().uri("/favicon.ico")).hasStatus(HttpStatus.NOT_FOUND);
		then(spiceDb).shouldHaveNoInteractions();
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
		then(spiceDb).should().hasAccess("lenak", "organizer");
		then(spiceDb).should().hasAccess("dvega", "organizer");
		then(spiceDb).shouldHaveNoMoreInteractions();
	}

	@Test
	void theAuthenticatedDemoOrganizerUsesTheMatchingSpiceDbSubjectAndRoute() throws Exception {
		var login = mockMvc.perform(formLogin().user("dvega").password("dvega"))
			.andExpect(status().is3xxRedirection())
			.andReturn();
		MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);

		mockMvc.perform(get("/organizer").session(session)).andExpect(status().isOk());
		then(spiceDb).should().hasAccess("dvega", "organizer");
	}

	@Test
	void aFailedLoginDoesNotLeaveAnOlderAuthenticatedIdentityInTheSession() throws Exception {
		var priorLogin = mockMvc.perform(formLogin().user("lenak").password("lenak"))
			.andExpect(status().is3xxRedirection())
			.andReturn();
		MockHttpSession session = (MockHttpSession) priorLogin.getRequest().getSession(false);

		mockMvc.perform(post("/login").param("username", "dvega").param("password", "wrong")
			.session(session).with(csrf()))
			.andExpect(status().is3xxRedirection());
		mockMvc.perform(get("/organizer")).andExpect(status().is3xxRedirection());
		then(spiceDb).should(never()).hasAccess("lenak", "organizer");
	}

	@Test
	void aSpiceDbDenialBlocksAnAuthenticatedRequest() {
		given(spiceDb.hasAccess("jordan", "speaker")).willReturn(false);
		assertThat(mvc.get().uri("/cfp").with(user("jordan").roles("SPEAKER")))
			.hasStatus(HttpStatus.FORBIDDEN);
	}

	@Test
	void anUnavailableSpiceDbConnectionDeniesAccess() {
		SpiceDbAuthorizationService unavailable = new SpiceDbAuthorizationService(
			RestClient.create("http://127.0.0.1:1"));
		assertThat(unavailable.hasAccess("lenak", "speaker")).isFalse();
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
