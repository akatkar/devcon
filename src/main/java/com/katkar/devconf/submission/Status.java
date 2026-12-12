package com.katkar.devconf.submission;

public enum Status {

	SUBMITTED("Submitted"), ACCEPTED("✓ Accepted"), REJECTED("Rejected"), WITHDRAWN("Withdrawn");

	private final String label;

	Status(String label) {
		this.label = label;
	}

	public String label() {
		return label;
	}

	public String css() {
		return name().toLowerCase();
	}

}
