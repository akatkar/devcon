package com.katkar.devconf.submission;

import org.jspecify.annotations.Nullable;

import java.util.Map;

/**
 * One thing a speaker has to fix before a talk can be submitted.
 *
 * @param field the form field, or null when it's about the whole submission
 * @param code a short machine-readable reason, such as TOO_SHORT
 * @param summary the line in the error box at the top of the form
 * @param detail the message under the field
 * @param facts extra numbers, such as the minimum and actual length
 */
public record Problem(@Nullable String field, String code, String summary, String detail, Map<String, Object> facts) {

}
