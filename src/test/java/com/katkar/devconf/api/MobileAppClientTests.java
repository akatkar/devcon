package com.katkar.devconf.api;

import com.katkar.devconf.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.client.ApiVersionInserter;

/**
 * The client side: a client, like the one in the VegaCon mobile app, sets its API
 * version once, and every request sends it. Boot points the RestTestClient at the
 * running server, so the test never needs to know the port.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(TestcontainersConfiguration.class)
class MobileAppClientTests {

	@Autowired
	RestTestClient client;

	@Test
	void newAppAsksForVersion2WithAHeader() {
		RestTestClient newApp = client.mutate()
			.apiVersionInserter(ApiVersionInserter.useHeader("API-Version"))
			.defaultApiVersion(2)
			.build();

		newApp.get()
			.uri("/api/schedule")
			.exchange()
			.expectStatus()
			.isOk()
			.expectHeader()
			.doesNotExist("Sunset")
			.expectBody()
			.jsonPath("$.sessions[0].speakers")
			.exists();
	}

	@Test
	void oldAppStillWorksAndLearnsVersion1IsGoingAway() {
		client.get()
			.uri("/api/schedule")
			.exchange()
			.expectStatus()
			.isOk()
			.expectHeader()
			.valueEquals("Sunset", "Sun, 31 Jan 2027 05:00:00 GMT")
			.expectBody()
			.jsonPath("$.sessions[0].speaker")
			.exists();
	}

}
