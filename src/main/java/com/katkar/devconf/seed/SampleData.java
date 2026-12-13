package com.katkar.devconf.seed;

import com.katkar.devconf.submission.Format;
import com.katkar.devconf.submission.Level;
import com.katkar.devconf.submission.Status;
import com.katkar.devconf.submission.Track;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

record SampleData(@NotNull @Valid ConferenceJson conference, @NotEmpty List<@Valid SpeakerJson> speakers,
                  @NotEmpty List<@Valid TalkJson> talks, List<@Valid BreakJson> breaks) {

    record ConferenceJson(@NotBlank String name, @NotBlank String city, @NotBlank String venue,
                          @NotBlank String timeZone, @NotNull LocalDate startsOn, @NotNull LocalDate endsOn,
                          @NotNull LocalDateTime cfpOpensAt, @NotNull LocalDateTime cfpClosesAt) {
    }

    record SpeakerJson(@NotBlank String name, @NotBlank @Email String email, @Nullable String jobTitle,
                       @Nullable String company, @Nullable String bio, @NotBlank String githubUsername,
                       @Nullable String avatarUrl) {
    }

    /** A submission. It has a session once it's on the schedule. */
    record TalkJson(@NotBlank String speaker, @NotBlank String title, @NotBlank String description,
                    @NotNull Level level, @NotNull Format format, @NotNull Track track, @NotNull Status status,
                    @NotNull LocalDateTime submittedAt, @Nullable @Valid SlotJson session) {
    }

    record BreakJson(@NotBlank String label, @NotNull LocalDate day, @NotNull LocalTime starts,
                     @NotNull LocalTime ends) {
    }

    record SlotJson(@NotBlank String room, @NotNull LocalDate day, @NotNull LocalTime starts,
                    @NotNull LocalTime ends) {
    }

}
