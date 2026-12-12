package com.katkar.devconf.schedule;

import org.springframework.data.annotation.Id;

import java.time.Instant;

/**
 * An accepted talk with a room and a time slot.
 */
public record Session(@Id Long id, Long conferenceId, Long submissionId, String room, Instant startsAt,
		Instant endsAt) {
}
