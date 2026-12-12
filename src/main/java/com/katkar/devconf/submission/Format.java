package com.katkar.devconf.submission;

import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public enum Format {

	TALK("Talk", "45 minutes, one speaker or two", true),
	WORKSHOP("Workshop", "Full day on the workshop day, 30 seats", true),
	LIGHTNING("Lightning", "10 minutes, no Q&A", true),
	/** Keynotes are invited, so speakers can't pick this format. */
	KEYNOTE("Keynote", "Invited, on the main stage", false);

	private final String label;

	private final String blurb;

	private final boolean submittable;

	public String label() {
		return label;
	}

	public String blurb() {
		return blurb;
	}

	public boolean submittable() {
		return submittable;
	}

	public static List<Format> submittableFormats() {
		return List.of(TALK, WORKSHOP, LIGHTNING);
	}

}
