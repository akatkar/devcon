package com.katkar.devconf.github;

import com.katkar.devconf.github.SyncResult.Mode;
import com.katkar.devconf.speaker.Speaker;
import com.katkar.devconf.speaker.SpeakerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import io.micrometer.context.ContextExecutorService;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Refreshes every speaker's name, company, bio, and avatar from GitHub, one speaker at a time.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class GitHubSync {

	private final SpeakerRepository speakers;
	private final GitHubProfiles profiles;

	public SyncResult refresh(Mode mode) {
		List<Speaker> onGitHub = speakers.findAll().stream().filter(s -> s.githubUsername() != null).toList();
		SyncStats stats = new SyncStats();
		long start = System.nanoTime();
		List<Outcome> outcomes = switch (mode) {
			case ONE_AT_A_TIME -> onGitHub.stream().map(s -> refresh(s, stats)).toList();
			case VIRTUAL_THREADS -> {
				List<Future<Outcome>> futures;
				// One new virtual thread per speaker. Closing the executor waits for them all.
				// A new thread starts without the current trace. The wrapper carries it over,
				// so every GitHub call lands in this request's trace.
				try (ExecutorService executor = ContextExecutorService.wrap(Executors.newVirtualThreadPerTaskExecutor())) {
					futures = onGitHub.stream().map(s -> executor.submit(() -> refresh(s, stats))).toList();
				}
				yield futures.stream().map(Future::resultNow).toList();
			}

		};
		Duration took = Duration.ofNanos(System.nanoTime() - start);
		return new SyncResult(mode, onGitHub.size(), count(outcomes, Outcome.UPDATED), stats.calls() - onGitHub.size(),
				count(outcomes, Outcome.FAILED), took, stats.peak());
	}

	private Outcome refresh(Speaker speaker, SyncStats stats) {
		String username = Objects.requireNonNull(speaker.githubUsername());
		try {
			GitHubUser user = profiles.fetch(username, stats);
			String name = user.name();
			Speaker refreshed = new Speaker(speaker.id(), name == null ? speaker.name() : name, speaker.email(),
					speaker.jobTitle(), or(user.company(), speaker.company()), or(user.bio(), speaker.bio()),
					username, or(user.avatarUrl(), speaker.avatarUrl()));
			if (refreshed.equals(speaker)) {
				return Outcome.UNCHANGED;
			}
			speakers.save(refreshed);
			return Outcome.UPDATED;
		}
		catch (RuntimeException ex) {
			log.warn("Kept the old profile for {}: {}", username, ex.getMessage());
			return Outcome.FAILED;
		}
	}

	/** GitHub leaves out what a user never filled in. Keep what we have then. */
	private static @Nullable String or(@Nullable String fresh, @Nullable String current) {
		return fresh == null ? current : fresh;
	}

	private static int count(List<Outcome> outcomes, Outcome outcome) {
		return (int) outcomes.stream().filter(o -> o == outcome).count();
	}

	private enum Outcome {

		UNCHANGED, UPDATED, FAILED

	}

}
