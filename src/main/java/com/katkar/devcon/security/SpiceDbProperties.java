package com.katkar.devcon.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@Getter
@Setter
@ConfigurationProperties(prefix = "devcon.spicedb")
public class SpiceDbProperties {

	private String endpoint = "http://localhost:8443";
	private String token = "";
	private Duration timeout = Duration.ofSeconds(1);

}
