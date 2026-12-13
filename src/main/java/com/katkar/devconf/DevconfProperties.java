package com.katkar.devconf;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * VegaCon settings from application.yaml. {@code @Validated} checks them on startup, so
 * a typo like {@code max-submissions-per-speaker: 0} stops the app with a clear message.
 *
 * @param cfp rules for the call for papers
 * @param rooms conference rooms and their seating capacities
 * @param today the date the app treats as today, so the demo keeps working after the real call for
 * papers closes; leave it out to use the real date
 */
@Validated
@ConfigurationProperties("devconf")
public record DevconfProperties(@NotNull @Valid Cfp cfp, @NotEmpty List<@Valid Room> rooms,
								@Nullable LocalDate today) {

	/**
	 * @param maxSubmissionsPerSpeaker maximum number of talks a speaker can submit; at least 1
	 * @param closingSoonDays days before the deadline to show the closing-soon message; 0 disables it
	 */
	public record Cfp(@Min(1) int maxSubmissionsPerSpeaker, @Min(0) int closingSoonDays) {
	}

	/**
	 * @param name room name shown on the schedule
	 * @param seats number of seats available in the room; must be positive
	 */
	public record Room(@NotBlank String name, @Positive int seats) {

		public String seatsLabel() {
			return String.format(Locale.US, "%,d seats", seats);
		}

	}

}
