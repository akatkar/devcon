package com.katkar.devconf.submission;

public enum Track {

	SPRING("Spring", "Spring Boot 4, Framework 7, data, security, and running it in production."),
	JAVA("Java", "The language and the JVM: virtual threads, records, pattern matching, performance."),
	AI("AI", "Spring AI, agents, retrieval, and building safely with AI coding tools.");

	private final String label;

	private final String blurb;

	Track(String label, String blurb) {
		this.label = label;
		this.blurb = blurb;
	}

	public String label() {
		return label;
	}

	public String blurb() {
		return blurb;
	}

	/** The CSS name for this track's colors. */
	public String css() {
		return name().toLowerCase();
	}


}
