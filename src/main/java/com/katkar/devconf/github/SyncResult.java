package com.katkar.devconf.github;

import java.time.Duration;
import java.util.Locale;

/**
 * What one refresh did, for the organizer dashboard.
 *
 * @param mode how the refresh ran
 * @param speakers profiles we asked GitHub for
 * @param updated speakers whose profile changed
 * @param retried extra calls because GitHub failed the first time
 * @param failed speakers we couldn't fetch, even after retrying. We keep their old profile.
 * @param took how long the whole refresh took
 * @param peak the most GitHub calls in flight at once
 */
public record SyncResult(Mode mode, int speakers, int updated, int retried, int failed, Duration took, int peak) {

	public enum Mode {

		ONE_AT_A_TIME("One at a time"),
		VIRTUAL_THREADS("Virtual threads");

		private final String label;

		Mode(String label) {
			this.label = label;
		}

		public String label() {
			return label;
		}

	}

	/** "12.3 s" */
	public String tookLabel() {
		return String.format(Locale.US, "%.1f s", took.toMillis() / 1000.0);
	}

}
