package com.katkar.devconf.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;

/**
 * After logging in, organizers land on their dashboard and everyone else on the home page.
 * If the login interrupted a request, like clicking "Get a ticket", that request still wins.
 */
class OrganizerLandsOnDashboard extends SavedRequestAwareAuthenticationSuccessHandler {

	@Override
	protected String determineTargetUrl(HttpServletRequest request, HttpServletResponse response,
										@Nullable Authentication authentication) {
		boolean organizer = authentication != null && authentication.getAuthorities()
			.stream()
			.anyMatch(authority -> "ROLE_ORGANIZER".equals(authority.getAuthority()));
		return organizer ? "/organizer" : super.determineTargetUrl(request, response, authentication);
	}

}
