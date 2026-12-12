package com.katkar.devconf.home;

import com.katkar.devconf.conference.Conference;
import com.katkar.devconf.conference.Conferences;
import com.katkar.devconf.schedule.Program;
import com.katkar.devconf.schedule.ScheduledTalk;
import com.katkar.devconf.submission.Track;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Arrays;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class LandingController {

    private final Conferences conferences;
    private final Program program;

    @GetMapping({"/", "/pages/landing"})
    public String landingPage(Model model) {
        Conference conference = conferences.current();
        List<ScheduledTalk> talks = program.talks(conference);

        List<TrackSummary> tracks = Arrays.stream(Track.values())
                .map(track -> new TrackSummary(track, talks.stream().filter(t -> t.submission().track() == track).count()))
                .toList();
        model.addAttribute("conference", conference);
        model.addAttribute("tracks", tracks);
        return "pages/landing";
    }
}
