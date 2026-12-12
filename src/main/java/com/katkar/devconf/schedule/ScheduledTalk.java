package com.katkar.devconf.schedule;

import com.katkar.devconf.speaker.Speaker;
import com.katkar.devconf.submission.Submission;

/**
 * A session together with its talk and its speaker.
 */
public record ScheduledTalk(Session session, Submission submission, Speaker speaker) {
}
