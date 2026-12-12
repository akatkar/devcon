package com.katkar.devconf.schedule;

import com.katkar.devconf.conference.Conferences;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
class LineupController {

	private final Conferences conferences;

	private final Lineup lineup;

	LineupController(Conferences conferences, Lineup lineup) {
		this.conferences = conferences;
		this.lineup = lineup;
	}

	@GetMapping("/speakers")
	String speakers(Model model) {
		model.addAttribute("speakers", lineup.speakersByName(conferences.current()));
		return "pages/speakers";
	}

	@GetMapping("/speakers/{id}")
	String speaker(@PathVariable Long id, Model model) {
		var profile = lineup.speaker(conferences.current(), id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		model.addAttribute("profile", profile);
		return "pages/speaker";
	}

}
