package com.katkar.devconf.schedule;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

final class Times {

	static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEE, MMMM d", Locale.US);

	static final DateTimeFormatter SHORT_DAY = DateTimeFormatter.ofPattern("EEE d", Locale.US);

	static final DateTimeFormatter ZONE = DateTimeFormatter.ofPattern("zzz", Locale.US);

	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.US);

	private Times() {
	}

	/** "Wed, June 9" */
	static String day(Instant instant, ZoneId zone) {
		return DAY.format(instant.atZone(zone));
	}

	/** "9:00 AM" */
	static String time(Instant instant, ZoneId zone) {
		return TIME.format(instant.atZone(zone));
	}

	/** "9:00 AM to 9:45 AM" */
	static String range(Instant starts, Instant ends, ZoneId zone) {
		return time(starts, zone) + " to " + time(ends, zone);
	}

}
