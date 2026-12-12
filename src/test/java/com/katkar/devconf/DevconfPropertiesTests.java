package com.katkar.devconf;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

/** A bad setting in application.yaml stops the app on startup, with a message that names it. */
class DevconfPropertiesTests {

	private final ApplicationContextRunner runner = new ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
		.withUserConfiguration(Config.class)
		.withPropertyValues("devconf.cfp.closing-soon-days=7", "devconf.rooms[0].name=Main Hall",
				"devconf.rooms[0].seats=1200");

	@Test
	void goodSettingsStart() {
		runner.withPropertyValues("devconf.cfp.max-submissions-per-speaker=3")
			.run(context -> assertThat(context).hasNotFailed());
	}

	@Test
	void zeroSubmissionsPerSpeakerStopsTheApp() {
		runner.withPropertyValues("devconf.cfp.max-submissions-per-speaker=0")
			.run(context -> assertThat(context).getFailure()
				.rootCause()
				.hasMessageContaining("cfp.maxSubmissionsPerSpeaker")
				.hasMessageContaining("must be greater than or equal to 1"));
	}

	@Configuration(proxyBeanMethods = false)
	@EnableConfigurationProperties(DevconfProperties.class)
	static class Config {

	}

}
