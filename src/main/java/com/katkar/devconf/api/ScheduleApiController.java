package com.katkar.devconf.api;

import com.katkar.devconf.conference.Conferences;
import com.katkar.devconf.schedule.Program;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.ZoneId;
import java.util.List;

@RestController
public class ScheduleApiController {

    private final Conferences conferences;
    private final Program program;

    public ScheduleApiController(Conferences conferences, Program program) {
        this.conferences = conferences;
        this.program = program;
    }

    @GetMapping("/api/schedule")
    public Schedule getSchedule() {
        var conference = conferences.current();
        ZoneId zone = conference.zone();
        List<Session> sessions = program.talks(conference).stream()
                .map(talk -> new Session(talk.submission().title(), talk.speaker().name(),
                        talk.session().room(), talk.session().startsAt().atZone(zone).toLocalDateTime()))
                .toList();
        return new Schedule(conference.name(), sessions);
    }
}
