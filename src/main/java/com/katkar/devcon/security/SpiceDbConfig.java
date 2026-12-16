package com.katkar.devcon.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
@RequiredArgsConstructor
public class SpiceDbConfig {

	private final SpiceDbProperties spiceDbProperties;

	@Bean
	public RestClient spiceDbRestClient() {
		if (spiceDbProperties.getToken().isBlank()) {
			throw new IllegalStateException("SPICEDB_TOKEN must be set to a valid token");
		}
		SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
		requestFactory.setConnectTimeout(spiceDbProperties.getTimeout());
		requestFactory.setReadTimeout(spiceDbProperties.getTimeout());
		return RestClient.builder()
				.baseUrl(spiceDbProperties.getEndpoint())
				.defaultHeader("Authorization", "Bearer " + spiceDbProperties.getToken())
				.requestFactory(requestFactory).build();
	}

}
