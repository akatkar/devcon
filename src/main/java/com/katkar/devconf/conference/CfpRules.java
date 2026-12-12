package com.katkar.devconf.conference;

/**
 * The call for papers rules, hard-coded for now. Video 10 moves them into application.yaml.
 */
public final class CfpRules {

	/** The most talks one speaker can send. */
	public static final int MAX_SUBMISSIONS_PER_SPEAKER = 3;

	/** Days before the deadline when the badge starts counting down. */
	public static final int CLOSING_SOON_DAYS = 7;

	private CfpRules() {
	}

}
