package com.katkar.devconf.security;

import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

/**
 * What a JTE template needs to know about the current request: who's logged in, and the
 * CSRF token for forms. Thymeleaf gets both from Spring for free. JTE templates are plain
 * Java, so the layout calls this instead of every page passing them along.
 */
public final class CurrentRequest {

	private CurrentRequest() {
	}

	/** The logged-in username, or null for an anonymous visitor. */
	public static @Nullable String username() {
		var authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || authentication instanceof AnonymousAuthenticationToken
				|| !authentication.isAuthenticated()) {
			return null;
		}
		return authentication.getName();
	}

	/** True when the logged-in user has this role, like "ORGANIZER". */
	public static boolean hasRole(String role) {
		var authentication = SecurityContextHolder.getContext().getAuthentication();
		return authentication != null && authentication.getAuthorities()
				.stream()
				.anyMatch(authority -> ("ROLE_" + role).equals(authority.getAuthority()));
	}

	/** The logged-in user for the nav, or null for an anonymous visitor. */
	public static @Nullable CurrentUser user() {
		RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
		return attributes == null ? null
				: (CurrentUser) attributes.getAttribute(CurrentUserInterceptor.ATTRIBUTE, RequestAttributes.SCOPE_REQUEST);
	}

	/** The CSRF token Spring Security expects on every POST. */
	public static @Nullable CsrfToken csrf() {
		RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
		return attributes == null ? null
				: (CsrfToken) attributes.getAttribute(CsrfToken.class.getName(), RequestAttributes.SCOPE_REQUEST);
	}

}
