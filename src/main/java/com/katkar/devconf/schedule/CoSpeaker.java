package com.katkar.devconf.schedule;

import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;

/** An additional presenter; the submission's original speaker remains its owner. */
public record CoSpeaker(@Id @Nullable Long id, Long submissionId, Long speakerId) {
}
