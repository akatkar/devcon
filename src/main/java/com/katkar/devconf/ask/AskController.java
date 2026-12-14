package com.katkar.devconf.ask;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * The chat widget on every page posts questions here. Each visitor's session gets its own
 * conversation, so the assistant remembers earlier questions.
 */
@RestController
class AskController {

	private static final String CONVERSATION = AskController.class.getName() + ".conversation";

	private final AskDevCon assistant;

	AskController(AskDevCon assistant) {
		this.assistant = assistant;
	}

	@PostMapping("/ask")
	ResponseEntity<AskDevCon.Answer> ask(@Valid @RequestBody Question question, HttpSession session) {
		AskDevCon.Answer answer = assistant.ask(conversationId(session), question.question());
		return ResponseEntity.status(answer.answered() ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE).body(answer);
	}

	/** The "New chat" button. The next question starts a fresh conversation. */
	@DeleteMapping("/ask")
	ResponseEntity<Void> newChat(HttpSession session) {
		if (session.getAttribute(CONVERSATION) instanceof String id) {
			assistant.forget(id);
			session.removeAttribute(CONVERSATION);
		}
		return ResponseEntity.noContent().build();
	}

	private static String conversationId(HttpSession session) {
		if (session.getAttribute(CONVERSATION) instanceof String id) {
			return id;
		}
		String id = UUID.randomUUID().toString();
		session.setAttribute(CONVERSATION, id);
		return id;
	}

	record Question(@NotBlank @Size(max = 500) String question) {
	}

}
