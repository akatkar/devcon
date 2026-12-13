package com.katkar.devconf.submission;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

import java.time.Instant;

import static java.util.Objects.requireNonNull;

/**
 * What a speaker types into the "Submit a talk" form.
 */
public record TalkForm(
		@NotBlank @Size(max = TalkForm.TITLE_MAX) @Nullable String title,
		@NotBlank @Size(min = TalkForm.DESCRIPTION_MIN, max = TalkForm.DESCRIPTION_MAX) @Nullable String description,
		@NotNull @Nullable Track track,
		@NotNull @Nullable Format format,
		@NotNull @Nullable Level level) {

	/** Normalize before Bean Validation, so counts and saved values agree. */
	public TalkForm {
		title = title == null ? null : title.strip();
		description = description == null ? null : description.strip();
	}

	public static final int TITLE_MAX = 90;

	public static final int DESCRIPTION_MIN = 280;

	public static final int DESCRIPTION_MAX = 2000;

	public static TalkForm empty() {
		return new TalkForm("", "", null, Format.TALK, null);
	}

	/**
	 * The talk as a new submission. Call it only after validation passed. Bean Validation
	 * checked these fields at runtime, and requireNonNull tells the compiler the same thing.
	 */
	Submission toSubmission(Long conferenceId, Long speakerId, Instant now) {
		return new Submission(null, conferenceId, speakerId, requireNonNull(title),
				requireNonNull(description), requireNonNull(level), requireNonNull(format),
				requireNonNull(track), Status.SUBMITTED, now);
	}


	public int titleLength() {
		return title == null ? 0 : title.length();
	}

	public int descriptionLength() {
		return description == null ? 0 : description.length();
	}

}
