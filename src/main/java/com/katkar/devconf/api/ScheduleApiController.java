package com.katkar.devconf.api;

import com.katkar.devconf.conference.Conference;
import com.katkar.devconf.conference.Conferences;
import com.katkar.devconf.schedule.Program;
import com.katkar.devconf.schedule.ScheduledTalk;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class ScheduleApiController {

    private final Conferences conferences;
    private final Program program;

    @GetMapping(path = {"/schedule", "/{version}/schedule"}, version = "1")
    ScheduleV1 getSchedule() {
        var conference = conferences.current();
        ZoneId zone = conference.zone();
        return new ScheduleV1(conference.name(), program.talks(conference).stream()
                .map(t -> new ScheduleV1.Session(t.submission().title(), t.speaker().name(), t.session().room(),
                        LocalDateTime.ofInstant(t.session().startsAt(), zone)))
                .toList());
    }

    /** Version 2 lists every speaker on a session, so a talk can have co-speakers. */
    @GetMapping(path = { "/schedule", "/{version}/schedule" }, version = "2")
    ScheduleV2 scheduleV2() {
        Conference conference = conferences.current();
        ZoneId zone = conference.zone();
        return new ScheduleV2(conference.name(), program.talks(conference).stream()
                .map(t -> new ScheduleV2.Session(t.submission().title(), speakers(t), t.session().room(),
                        LocalDateTime.ofInstant(t.session().startsAt(), zone)))
                .toList());
    }

    private static List<ScheduleV2.Speaker> speakers(ScheduledTalk talk) {
        return talk.speakers().stream().map(s -> new ScheduleV2.Speaker(s.name(), s.githubUsername())).toList();
    }

    record ScheduleV1(String conference, List<Session> sessions) {

        record Session(String title, String speaker, String room, LocalDateTime startsAt) {
        }

    }

    record ScheduleV2(String conference, List<Session> sessions) {

        record Session(String title, List<Speaker> speakers, String room, LocalDateTime startsAt) {
        }

        record Speaker(String name, @Nullable String github) {
        }

    }

}
