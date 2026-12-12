package com.katkar.devconf.tickets;

import com.katkar.devconf.security.CurrentRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * VegaCon is fictional, so "Get a ticket" leads here: an attendee (logged in with the
 * ATTENDEE role) learns there's no real event, and where to learn the Spring behind it.
 */
@Controller
class TicketsController {

	@GetMapping("/tickets")
	String tickets(Model model) {
		model.addAttribute("username", CurrentRequest.username());
		return "pages/tickets";
	}

}
