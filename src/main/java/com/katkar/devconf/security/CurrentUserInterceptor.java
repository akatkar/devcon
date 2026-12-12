package com.katkar.devconf.security;

import com.katkar.devconf.security.CurrentUser;
import com.katkar.devconf.speaker.SignedInSpeaker;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Works out who's logged in once per request, so the layout's nav looks the same on every
 * page. Without it, only pages that passed the speaker to the layout showed the avatar.
 */
@Component
class CurrentUserInterceptor implements HandlerInterceptor {

	static final String ATTRIBUTE = CurrentUser.class.getName();

	private final SignedInSpeaker signedIn;

	CurrentUserInterceptor(SignedInSpeaker signedIn) {
		this.signedIn = signedIn;
	}

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
		String username = CurrentRequest.username();
		if (username != null) {
			CurrentUser user = signedIn.find()
				.map(speaker -> new CurrentUser(String.valueOf(speaker.githubUsername()), speaker.avatarUrl(),
						speaker.initials(), true))
				.orElseGet(() -> new CurrentUser(username, null, username.substring(0, 1).toUpperCase(), false));
			request.setAttribute(ATTRIBUTE, user);
		}
		return true;
	}




}
