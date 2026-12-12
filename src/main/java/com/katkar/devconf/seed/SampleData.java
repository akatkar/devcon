package com.katkar.devconf.seed;

import com.katkar.devconf.submission.Format;
import com.katkar.devconf.submission.Level;
import com.katkar.devconf.submission.Status;
import com.katkar.devconf.submission.Track;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

record SampleData(@Valid ConferenceJson conference, List<SpeakerJson> speakers, List<@Valid TalkJson> talks,
                  List<BreakJson> breaks) {

    record ConferenceJson(String name, String city, String venue, String timeZone, LocalDate startsOn,
                          LocalDate endsOn, LocalDateTime cfpOpensAt, LocalDateTime cfpClosesAt) {
    }

    record SpeakerJson(String name, String email, String jobTitle, String company, String bio,
                       String githubUsername, String avatarUrl) {
    }

    /** A submission. It has a session once it's on the schedule. */
    record TalkJson(String speaker, @NotBlank String title, String description, Level level, Format format, Track track,
                    Status status, LocalDateTime submittedAt, SlotJson session) {
    }

    record BreakJson(String label, LocalDate day, LocalTime starts, LocalTime ends) {
    }

    record SlotJson(String room, LocalDate day, LocalTime starts, LocalTime ends) {
    }

}
