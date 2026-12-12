package com.katkar.devconf.conference;

import org.springframework.stereotype.Service;

@Service
public class Conferences {

	private final ConferenceRepository repository;

	Conferences(ConferenceRepository repository) {
		this.repository = repository;
	}

	public Conference current() {
		return repository.findFirstByOrderByStartsOnDesc()
			.orElseThrow(() -> new IllegalStateException("No conference yet. Load the sample data first."));
	}

}
