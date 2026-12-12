package com.katkar.devconf.schedule;

import com.katkar.devconf.conference.Conferences;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
class TalkController {

	private final Conferences conferences;
	private final Talks talks;

	TalkController(Conferences conferences, Talks talks) {
		this.conferences = conferences;
		this.talks = talks;
	}

	@GetMapping("/talks/{id}")
	String talk(@PathVariable Long id, Model model) {
		var talk = talks.talk(conferences.current(), id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		model.addAttribute("talk", talk);
		return "pages/talk";
	}
}
