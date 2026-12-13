package com.katkar.devconf.schedule;

import com.katkar.devconf.speaker.Speaker;
import com.katkar.devconf.submission.Submission;

import java.util.List;
import java.util.stream.Collectors;

/**
 * A session together with its talk and its speaker.
 */
public record ScheduledTalk(Session session, Submission submission, List<Speaker> speakers) {

    public ScheduledTalk {
        speakers = List.copyOf(speakers);
        if (speakers.isEmpty()) {
            throw new IllegalArgumentException("A scheduled talk needs a speaker");
        }
    }

    public Speaker speaker() {
        return speakers.getFirst();
    }

    public String speakerNames() {
        return speakers.stream().map(Speaker::name).collect(Collectors.joining(" & "));
    }

}
