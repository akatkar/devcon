package com.katkar.devconf.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration(proxyBeanMethods = false)
class WebConfig implements WebMvcConfigurer {

	private final CurrentUserInterceptor currentUser;

	WebConfig(CurrentUserInterceptor currentUser) {
		this.currentUser = currentUser;
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		// Pages only. CSS, JavaScript, and images don't need to know who's logged in.
		registry.addInterceptor(currentUser)
			.excludePathPatterns("/css/**", "/images/**", "/favicon.svg", "/api/**");
	}

}
