package com.katkar.devconf.api;

import com.katkar.devconf.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ApiVersioningTests {

	@Autowired
	MockMvcTester mvc;

	@Test
	void headerAsksForVersion2() {
		assertThat(mvc.get().uri("/api/schedule").header("API-Version", "2")).hasStatusOk()
			.bodyJson()
			.hasPath("$.sessions[0].speakers[0].name")
			.doesNotHavePath("$.sessions[0].speaker");
	}

	@Test
	void pathAsksForVersion2() {
		assertThat(mvc.get().uri("/api/v2/schedule")).hasStatusOk().bodyJson().hasPath("$.sessions[0].speakers");
	}

	@Test
	void pathWinsOverTheHeader() {
		assertThat(mvc.get().uri("/api/v2/schedule").header("API-Version", "1")).hasStatusOk()
			.bodyJson()
			.hasPath("$.sessions[0].speakers");
	}

	@Test
	void noVersionMeansVersion1ForTheFirstMobileApp() {
		assertThat(mvc.get().uri("/api/schedule")).hasStatusOk()
			.bodyJson()
			.hasPath("$.sessions[0].speaker")
			.doesNotHavePath("$.sessions[0].speakers");
	}

	@Test
	void version1SaysItIsGoingAway() {
		var result = mvc.get().uri("/api/v1/schedule").exchange();
		assertThat(result).hasStatusOk()
			.hasHeader("Sunset", "Sun, 31 Jan 2027 05:00:00 GMT")
			.hasHeader("Link", "</api/versions>; rel=\"deprecation\"; type=\"application/json\"");
		assertThat(result).headers().containsHeader("Deprecation");
	}

	@Test
	void version2HasNoDeprecationHeaders() {
		assertThat(mvc.get().uri("/api/v2/schedule")).headers()
			.doesNotContainHeader("Deprecation")
			.doesNotContainHeader("Sunset");
	}

	@Test
	void webPagesHaveNoDeprecationHeaders() {
		assertThat(mvc.get().uri("/")).hasStatusOk().headers().doesNotContainHeader("Deprecation");
	}

	@Test
	void versionsPageExplainsTheSunsetInPlainWords() {
		assertThat(mvc.get().uri("/api/versions")).hasStatusOk()
			.bodyJson()
			.extractingPath("$.versions[0].message")
			.isEqualTo("Version 1 has an announced sunset of January 31, 2027."
					+ " This demo sends deprecation headers but keeps version 1 available."
					+ " Switch to version 2, which lists every speaker on a session.");
	}

	@Test
	void unknownVersionIsABadRequest() {
		assertThat(mvc.get().uri("/api/schedule").header("API-Version", "3")).hasStatus(HttpStatus.BAD_REQUEST);
	}

}
