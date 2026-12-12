package com.katkar.devconf.conference;

import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static com.katkar.devconf.conference.Cfp.CLOSED;
import static com.katkar.devconf.conference.Cfp.NOT_OPEN;

/**
 * The pill that tells visitors whether they can still submit a talk.
 */
public record CfpBadge(Cfp cfp, String text, String style) {

	private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);

	private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("MMM d, yyyy, h:mm a z", Locale.US);

	public static CfpBadge of(Conference conference, Instant now, int closingSoonDays) {
		return of(conference, now, closingSoonDays, DATE);
	}

	public static CfpBadge withTime(Conference conference, Instant now, int closingSoonDays) {
		return of(conference, now, closingSoonDays, DATE_TIME);
	}

	private static CfpBadge of(Conference conference, Instant now, int closingSoonDays, DateTimeFormatter format) {
		return switch (conference.cfp(now)) {
			case NOT_OPEN -> new CfpBadge(Cfp.NOT_OPEN, "CFP opens " + format.format(conference.cfpOpensAt().atZone(conference.zone())), "upcoming");
			case CLOSED -> new CfpBadge(Cfp.CLOSED, "CFP closed", "closed");
			case OPEN -> {
				long daysLeft = Duration.between(now, conference.cfpClosesAt()).toDays();
				if (daysLeft < closingSoonDays) {
					yield new CfpBadge(Cfp.OPEN, daysLeft == 0 ? "CFP closes today" : "CFP closes in " + days(daysLeft), "closing");
				}
				yield new CfpBadge(Cfp.OPEN, "CFP open until " + format.format(conference.cfpClosesAt().atZone(conference.zone())), "open");
			}
		};
	}

	private static String days(long days) {
		return days == 1 ? "1 day" : days + " days";
	}

}
