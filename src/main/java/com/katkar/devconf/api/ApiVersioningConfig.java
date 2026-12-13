package com.katkar.devconf.api;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.accept.StandardApiVersionDeprecationHandler;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.net.URI;
import java.time.ZoneOffset;

/**
 * Two ways for a client to ask for a version:
 * <ol>
 * <li>In the path: {@code GET /api/v2/schedule}</li>
 * <li>In a header: {@code GET /api/schedule} with {@code API-Version: 2}</li>
 * </ol>
 * Resolvers run in the order you add them, and the first one to find a version wins.
 * The path goes first, so {@code /api/v2/...} wins over an {@code API-Version} header.
 * Requests with neither use version 1.
 */
@Configuration(proxyBeanMethods = false)
class ApiVersioningConfig implements WebMvcConfigurer {

	@Override
	public void configureApiVersioning(ApiVersionConfigurer configurer) {
		configurer
			// Only paths like /api/v1/... carry a version. Everything else falls through to the header.
			.usePathSegment(1, path -> path.value().matches("/api/v\\d+/.*"))
			.useRequestHeader("API-Version")
			.setDefaultVersion("1")
			.setDeprecationHandler(deprecations());
	}

	/**
	 * Version 1 responses get Deprecation, Sunset, and Link headers, so clients learn
	 * it's going away and where to read more.
	 */
	private StandardApiVersionDeprecationHandler deprecations() {
		var handler = new StandardApiVersionDeprecationHandler();
		handler.configureVersion("1")
			.setDeprecationDate(ApiVersions.V1_DEPRECATED)
			// HTTP dates are in GMT: Sun, 31 Jan 2027 05:00:00 GMT
			.setSunsetDate(ApiVersions.V1_SUNSET.withZoneSameInstant(ZoneOffset.UTC))
			.setDeprecationLink(URI.create("/api/versions"), MediaType.APPLICATION_JSON)
			// Only API calls. The web pages also get the default version, 1.
			.setRequestPredicate(request -> request.getRequestURI().startsWith("/api/")
					&& !request.getRequestURI().equals("/api/versions"));
		return handler;
	}

}
