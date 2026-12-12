package com.katkar.devconf.api;

import com.katkar.devconf.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * The schedule API over real HTTP, the way the mobile app calls it. With a random port,
 * Boot starts the server and points the RestTestClient at it, so the test never needs to
 * know the port. A RestTestClient can also bind to MockMvc, a single controller, or any URL.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(TestcontainersConfiguration.class)
class ScheduleApiTests {

	@Autowired
	RestTestClient client;

	@Test
	void theScheduleIsJsonAndOpenToEveryone() {
		client.get()
			.uri("/api/schedule")
			.exchange()
			.expectStatus()
			.isOk()
			.expectHeader()
			.contentType(MediaType.APPLICATION_JSON)
			.expectBody()
			.jsonPath("$.conference")
			.isEqualTo("DevCon 2027")
			.jsonPath("$.sessions.length()")
			.isEqualTo(39);
	}

	@Test
	void anApiErrorIsAProblemDetail() {
		client.get()
			.uri("/api/schedule")
			.accept(MediaType.APPLICATION_XML)
			.exchange()
			.expectStatus()
			.isEqualTo(406)
			.expectHeader()
			.contentType(MediaType.APPLICATION_PROBLEM_JSON)
			.expectBody()
			.jsonPath("$.status")
			.isEqualTo(406);
	}

}
