package com.katkar.devconf.api;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * The dates for retiring version 1 of the API, in one place.
 */
final class ApiVersions {

	private static final ZoneId EASTERN = ZoneId.of("America/New_York");

	/** Version 1 is deprecated from this day on. */
	static final ZonedDateTime V1_DEPRECATED = LocalDate.of(2026, 9, 24).atStartOfDay(EASTERN);

	/** Announced retirement date for the demo; the header does not disable version 1. */
	static final ZonedDateTime V1_SUNSET = LocalDate.of(2027, 1, 31).atStartOfDay(EASTERN);

	private ApiVersions() {
	}

	/** "January 31, 2027" */
	static String sunsetDay() {
		return DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US).format(V1_SUNSET);
	}

}
