package com.katkar.devconf.github;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

/**
 * The part of the GitHub API that VegaCon uses. Spring writes the implementation: you
 * describe the call, and an HTTP interface client makes it. The base URL and headers live
 * in application.yaml under {@code spring.http.serviceclient.github}.
 */
@HttpExchange(accept = "application/vnd.github+json")
public interface GitHub {

	@GetExchange("/users/{username}")
	GitHubUser user(@PathVariable String username);

}
