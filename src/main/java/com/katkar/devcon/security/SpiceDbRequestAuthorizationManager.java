package com.katkar.devcon.security;

import java.util.function.Supplier;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

/** Maps HTTP requests onto the existing route groups and delegates every decision to SpiceDB. */
@Component
public class SpiceDbRequestAuthorizationManager implements AuthorizationManager<RequestAuthorizationContext> {

	private static final AntPathMatcher PATHS = new AntPathMatcher();
	private final SpiceDbAuthorizationService authorization;

	public SpiceDbRequestAuthorizationManager(SpiceDbAuthorizationService authorization) {
		this.authorization = authorization;
	}

	@Override
	public AuthorizationDecision authorize(Supplier<? extends Authentication> authentication,
			RequestAuthorizationContext context) {
		HttpServletRequest request = context.getRequest();
		String route = routeFor(request);
		if ("static".equals(route)) {
			return new AuthorizationDecision(true);
		}
		Authentication current = authentication.get();
		if (("public".equals(route) || "home".equals(route)) && (current == null || !current.isAuthenticated()
				|| current instanceof org.springframework.security.authentication.AnonymousAuthenticationToken)) {
			return new AuthorizationDecision(authorization.hasAccess("anonymous", route));
		}
		if (current == null || !current.isAuthenticated()
				|| current instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) {
			throw new AuthenticationCredentialsNotFoundException("Authentication is required");
		}
		return new AuthorizationDecision(authorization.hasAccess(subjectId(current.getName()), route));
	}

	static String routeFor(HttpServletRequest request) {
		String contextPath = request.getContextPath();
		String requestUri = request.getRequestURI();
		String path = requestUri.startsWith(contextPath) ? requestUri.substring(contextPath.length()) : requestUri;
		String method = request.getMethod();
		if (path.equals("/favicon.svg") || path.equals("/favicon.ico")
				|| matches(path, "/css/**", "/js/**", "/images/**", "/webjars/**")) {
			return "static";
		}
		if ("GET".equals(method) && path.equals("/")) {
			return "home";
		}
		if (path.equals("/login") || path.equals("/error")
				|| ("GET".equals(method) && matches(path, "/schedule", "/speakers", "/speakers/*", "/talks/*"))
				|| ("GET".equals(method) && matches(path, "/api/schedule", "/api/*/schedule", "/api/versions"))
				|| (("POST".equals(method) || "DELETE".equals(method)) && path.equals("/ask"))
				|| ("GET".equals(method) && matches(path, "/fake-github/**"))) {
			return "public";
		}
		if (matches(path, "/cfp", "/cfp/**", "/my/**")) {
			return "speaker";
		}
		if (matches(path, "/organizer/**")) {
			return "organizer";
		}
		if (matches(path, "/tickets/**")) {
			return "attendee";
		}
		return "authenticated";
	}

	private static boolean matches(String path, String... patterns) {
		for (String pattern : patterns) {
			if (PATHS.match(pattern, path)) {
				return true;
			}
		}
		return false;
	}

	private static String subjectId(String username) {
		return username;
	}
}
