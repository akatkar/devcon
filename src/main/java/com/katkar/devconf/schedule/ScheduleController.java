package com.katkar.devconf.schedule;

import com.katkar.devconf.conference.Conferences;
import com.katkar.devconf.submission.Format;
import com.katkar.devconf.submission.Track;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@Slf4j
@RequiredArgsConstructor
class ScheduleController {

	private final Conferences conferences;
	private final Schedule schedule;

	@GetMapping("/schedule")
	String schedule(@RequestParam(required = false) @Nullable LocalDate day,
                    @RequestParam(required = false) @Nullable Track track,
                    @RequestParam(required = false) @Nullable Format format, Model model) {
		log.atInfo().log("ScheduleController.schedule(day={}, track={}, format={})", day, track, format);
		model.addAttribute("schedule", schedule.day(conferences.current(), day, track, format));
		return "pages/schedule";
	}

}
