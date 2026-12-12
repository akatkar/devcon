package com.katkar.devconf.submission;

import org.springframework.data.annotation.Id;

import java.time.Instant;
import java.time.OffsetDateTime;

public record Submission(
        @Id Long id,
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

}
