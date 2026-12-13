package com.katkar.devconf.github;

import lombok.RequiredArgsConstructor;
import org.springframework.resilience.annotation.ConcurrencyLimit;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;

/**
 * Fetches one GitHub profile. GitHub has bad moments, so a 5xx gets three more tries,
 * 100ms apart and doubling. A 404 won't fix itself, so it fails right away.
 * {@code @Retryable} works because GitHubConfig turns on {@code @EnableResilientMethods}.
 * {@code @ConcurrencyLimit} keeps us to 10 calls at once, however many threads ask.
 * Both annotations work because GitHubConfig turns on {@code @EnableResilientMethods}.
 */
@Component
@RequiredArgsConstructor
class GitHubProfiles {

	private final GitHub gitHub;

	@ConcurrencyLimit(10)
	@Retryable(includes = HttpServerErrorException.class, maxRetries = 3, delay = 100, multiplier = 2)
	public GitHubUser fetch(String username, SyncStats stats) {
		return stats.call(() -> gitHub.user(username));
	}

}
