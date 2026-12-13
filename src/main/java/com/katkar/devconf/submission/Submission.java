package com.katkar.devconf.submission;

import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Objects;

public record Submission(
        @Id @Nullable Long id,
        Long conferenceId,
        Long speakerId,
        String title,
        String description,
        Level level,
        Format format,
        Track track,
        Status status,
        Instant submittedAt) {

    /**
     * The same submission with the organizer's decision. Only a talk still in review can be
     * decided, and the decision has to be ACCEPTED or REJECTED.
     */
    public Submission decide(Status decision) {
        if (status != Status.SUBMITTED) {
            throw new IllegalStateException("\"" + title + "\" already has a decision: " + status);
        }
        if (decision != Status.ACCEPTED && decision != Status.REJECTED) {
            throw new IllegalArgumentException("A decision is ACCEPTED or REJECTED, not " + decision);
        }
        return new Submission(id, conferenceId, speakerId, title, description, level, format, track, decision,
                submittedAt);
    }

    /** The id of a saved row. It's only null before the first save. */
    public Long requireId() {
        return Objects.requireNonNull(id, "Submission isn't saved yet, so it has no id");
    }

}
