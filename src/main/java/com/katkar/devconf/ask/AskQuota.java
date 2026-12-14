package com.katkar.devconf.ask;

import jakarta.servlet.http.HttpSession;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Counts questions against {@link AskLimits}. The counts live in memory, which is fine for
 * one server: a restart only gives everyone a fresh start.
 */
@Component
class AskQuota {

	private static final String WINDOW = AskQuota.class.getName() + ".window";

	private static final Duration HOUR = Duration.ofHours(1);

	private final AskLimits limits;

	private final Clock clock;

	private @Nullable LocalDate day;

	private int askedToday;

	AskQuota(AskLimits limits, Clock clock) {
		this.limits = limits;
		this.clock = clock;
	}

	/** Count one question, unless it's over a limit. The visitor limit is checked first. */
	synchronized Result take(HttpSession session) {
		Instant now = clock.instant();
		Window window = session.getAttribute(WINDOW) instanceof Window w && now.isBefore(w.start().plus(HOUR)) ? w
				: new Window(now, 0);
		if (window.count() >= limits.perVisitorPerHour()) {
			return Result.VISITOR_LIMIT;
		}
		LocalDate today = LocalDate.now(clock);
		if (!today.equals(day)) {
			day = today;
			askedToday = 0;
		}
		if (askedToday >= limits.perDay()) {
			return Result.DAILY_LIMIT;
		}
		askedToday++;
		session.setAttribute(WINDOW, new Window(window.start(), window.count() + 1));
		return Result.OK;
	}

	enum Result {

		OK, VISITOR_LIMIT, DAILY_LIMIT

	}

	/** One visitor's hour: when it started and how many questions so far. */
	record Window(Instant start, int count) implements java.io.Serializable {
	}

}
