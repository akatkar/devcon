package com.katkar.devconf.schedule;

import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;

import java.time.Instant;

/**
 * Coffee, lunch, and anything else that spans every room.
 */
public record ScheduleBreak(@Id @Nullable Long id, Long conferenceId, String label, Instant startsAt, Instant endsAt) {
}
