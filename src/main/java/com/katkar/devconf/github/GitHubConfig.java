package com.katkar.devconf.github;

import org.springframework.context.annotation.Configuration;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.web.service.registry.ImportHttpServices;

/**
 * One annotation registers the GitHub HTTP interface client. Boot configures it from
 * {@code spring.http.serviceclient.github}: no RestClient or proxy factory to wire by hand.
 * {@code @EnableResilientMethods} turns on {@code @ConcurrencyLimit} (and {@code @Retryable}).
 */
@Configuration(proxyBeanMethods = false)
@ImportHttpServices(group = "github", types = GitHub.class)
@EnableResilientMethods
class GitHubConfig {

}
