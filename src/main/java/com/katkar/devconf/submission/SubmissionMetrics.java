package com.katkar.devconf.submission;

import com.katkar.devconf.conference.Conferences;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * How the call for papers is going, as metrics. A counter goes up with every new talk,
 * tagged with its track and format. A gauge reports how many talks still need a decision.
 * Micrometer sends both over OTLP, and Grafana charts them.
 */
@Component
class SubmissionMetrics {

	private final MeterRegistry registry;

	SubmissionMetrics(MeterRegistry registry, Conferences conferences, SubmissionRepository submissions) {
		this.registry = registry;
		// Micrometer asks for the value each time it exports, about once a minute
		Gauge.builder("vegacon.submissions.pending",
				() -> submissions.countByConferenceIdAndStatus(conferences.current().requireId(), Status.SUBMITTED))
			.description("Talks that still need a decision")
			.register(registry);
	}

	void submitted(Submission submission) {
		registry.counter("vegacon.submissions", "track", tag(submission.track()), "format", tag(submission.format()))
			.increment();
	}

	private static String tag(Enum<?> value) {
		return value.name().toLowerCase(Locale.US);
	}

}
