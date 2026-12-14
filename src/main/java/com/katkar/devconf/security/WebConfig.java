package com.katkar.devconf.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration(proxyBeanMethods = false)
@RequiredArgsConstructor
class WebConfig implements WebMvcConfigurer {

	private final CurrentUserInterceptor currentUser;

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		// Pages only. CSS, JavaScript, and images don't need to know who's logged in.
		registry.addInterceptor(currentUser)
			.excludePathPatterns("/css/**", "/js/**", "/images/**", "/favicon.svg", "/api/**", "/fake-github/**");
	}

}
