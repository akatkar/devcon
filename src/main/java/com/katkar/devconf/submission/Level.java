package com.katkar.devconf.submission;

public enum Level {

	BEGINNER("Beginner"), INTERMEDIATE("Intermediate"), ADVANCED("Advanced");

	private final String label;

	Level(String label) {
		this.label = label;
	}

	public String label() {
		return label;
	}

}
