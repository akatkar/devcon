package com.katkar.devcon;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import com.katkar.devcon.security.SpiceDbAuthorizationService;
import org.springframework.web.client.RestClient;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

	@Bean
	@ServiceConnection
	PostgreSQLContainer postgresContainer() {
		return new PostgreSQLContainer(DockerImageName.parse("postgres:18"));
	}

	@Bean
	@Primary
	SpiceDbAuthorizationService testSpiceDbAuthorizationService() {
		return new SpiceDbAuthorizationService(RestClient.create("http://localhost:1")) {
			@Override
			public boolean hasAccess(String subjectId, String route) {
				return switch (route) {
					case "home", "public", "authenticated" -> true;
					case "speaker" -> subjectId.equals("lenak") || subjectId.equals("dvega");
					case "organizer" -> subjectId.equals("dvega");
					case "attendee" -> subjectId.equals("jordan") || subjectId.equals("dvega");
					default -> false;
				};
			}
		};
	}

}
