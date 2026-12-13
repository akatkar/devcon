package com.katkar.devconf;

import org.jspecify.annotations.Nullable;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@SpringBootApplication
@ConfigurationPropertiesScan
public class DevconfApplication {

	public static void main(String[] args) {
		SpringApplication.run(DevconfApplication.class, args);
	}

	/** The one place the app asks for "now". Tests swap in a fixed clock. */
	@Bean
	Clock clock(DevconfProperties devconfProperties) {
		return demoClock(Clock.systemUTC(), devconfProperties.today());
	}

	/**
	 * The clock the whole app reads. VegaCon 2027 has real dates, and its call for papers
	 * closes on February 15, 2027. With {@code vegacon.today} set, the clock moves back (or
	 * forward) by whole days so the app starts on that date. The time of day stays real and
	 * the clock keeps ticking. Without the setting, it's the real clock.
	 */
	static Clock demoClock(Clock real, @Nullable LocalDate today) {
		if (today == null) {
			return real;
		}
		long days = ChronoUnit.DAYS.between(LocalDate.now(real), today);
		return Clock.offset(real, Duration.ofDays(days));
	}

}
