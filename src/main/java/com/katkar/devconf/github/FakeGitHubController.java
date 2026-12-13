package com.katkar.devconf.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * A stand-in for api.github.com, inside VegaCon. The speakers are fictional, and their
 * usernames might belong to real strangers on GitHub, so the demo never calls the real API.
 * It answers {@code GET /fake-github/users/{username}} from the seed file, slowly and
 * sometimes with a failure, depending on {@link FakeGitHubProperties}.
 */
@RestController
@RequestMapping("/fake-github")
class FakeGitHubController {

	private final Map<String, GitHubUser> users;

	private volatile Duration latency;

	private volatile int failEvery;

	private final AtomicLong requests = new AtomicLong();

	FakeGitHubController(JsonMapper jsonMapper, @Value("classpath:data/devconf-2027.json") Resource seed,
                         FakeGitHubProperties properties) throws IOException {
		this.users = jsonMapper.readValue(seed.getInputStream(), Seed.class)
			.speakers()
			.stream()
			.map(s -> new GitHubUser(s.githubUsername(), s.name(), s.company(), s.bio(), s.avatarUrl()))
			.collect(Collectors.toMap(GitHubUser::login, Function.identity()));
		this.latency = properties.latency();
		this.failEvery = properties.failEvery();
	}

	@GetMapping("/users/{username}")
	GitHubUser user(@PathVariable String username) throws InterruptedException {
		Thread.sleep(latency);
		long n = requests.incrementAndGet();
		if (failEvery > 0 && n % failEvery == 0) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Fake GitHub is having a moment");
		}
		GitHubUser user = users.get(username);
		if (user == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No GitHub user " + username);
		}
		return user;
	}

	/** Turn the dials and start counting requests again. Tests use this. */
	void reset(Duration latency, int failEvery) {
		this.latency = latency;
		this.failEvery = failEvery;
		requests.set(0);
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	record Seed(List<SeedSpeaker> speakers) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	record SeedSpeaker(String name, String githubUsername, @Nullable String company, @Nullable String bio,
			@Nullable String avatarUrl) {
	}

}
