package com.katkar.devconf.ask;

import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * How many questions Ask VegaCon answers. Every answer is a paid call to the model, and the
 * chat is open to anyone, so a public site needs a ceiling.
 *
 * @param perVisitorPerHour questions one visitor (one browser session) can ask in an hour
 * @param perDay questions the whole site answers in a day, for everyone together. A script
 * that drops its cookies gets a new session every time, so only this limit stops it.
 */
@Validated
@ConfigurationProperties("devconf.ask")
record AskLimits(@Positive int perVisitorPerHour, @Positive int perDay) {
}
