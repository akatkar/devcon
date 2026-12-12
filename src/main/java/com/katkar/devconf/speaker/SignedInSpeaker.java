package com.katkar.devconf.speaker;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/**
 * The speaker who is logged in. Speakers log in with their GitHub username, which
 * links the login to their speaker profile.
 */
@Component
public class SignedInSpeaker {

	/** Demo logins that aren't a GitHub username: the organizer is Dan, the speaker is Lena. */
	private static final Map<String, String> GITHUB_USERNAMES = Map.of("dvega", "danvega", "lenak", "lena-kowalski");

	private final SpeakerRepository speakers;

	SignedInSpeaker(SpeakerRepository speakers) {
		this.speakers = speakers;
	}

	public Speaker get() {
		return find().orElseThrow(() -> new IllegalStateException("The logged-in user has no speaker profile"));
	}

	/** The logged-in user's speaker profile, if they have one. Empty for visitors and attendees. */
	public Optional<Speaker> find() {
		var authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
			return Optional.empty();
		}
		String username = authentication.getName();
		return speakers.findByGithubUsername(GITHUB_USERNAMES.getOrDefault(username, username));
	}

}
