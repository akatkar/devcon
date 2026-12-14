package com.katkar.devconf.submission;

import com.katkar.devconf.DevconfProperties;
import com.katkar.devconf.conference.*;
import com.katkar.devconf.speaker.SignedInSpeaker;
import com.katkar.devconf.speaker.Speaker;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Clock;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Controller
@RequiredArgsConstructor
class CfpController {

	private static final DateTimeFormatter CLOSED_AT = DateTimeFormatter.ofPattern("MMM d, yyyy 'at' h:mm a z", Locale.US);

	private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US);

	private static final DateTimeFormatter WORKSHOP_DAY = DateTimeFormatter.ofPattern("EEE, MMMM d", Locale.US);

	private final Conferences conferences;
	private final SignedInSpeaker signedIn;
	private final SubmissionRepository submissions;
	private final DevconfProperties properties;
	private final Clock clock;
	private final SubmissionMetrics metrics;

	@GetMapping("/cfp")
	ModelAndView form() {
		return view(TalkForm.empty(), List.of(), HttpStatus.OK);
	}

	@PostMapping("/cfp")
	ModelAndView submit(@Valid TalkForm form, BindingResult result, RedirectAttributes redirect) {
		Conference conference = conferences.current();
		Speaker me = signedIn.get();
		Instant now = clock.instant();

		// The CFP has a closing date. After it, the form can't be sent at all.
		if (conference.cfp(now) != Cfp.OPEN) {
			return view(form, List.of(), HttpStatus.CONFLICT);
		}

		List<Problem> problems = problems(result, form);
		long mine = submissions.countByConferenceIdAndSpeakerIdAndStatusNot(conference.requireId(), me.requireId(), Status.WITHDRAWN);
		int max = properties.cfp().maxSubmissionsPerSpeaker();
		if (problems.isEmpty() && mine >= max) {
			problems.add(new Problem(null, "LIMIT_REACHED",
					"You already have " + mine + " submissions for " + conference.name(),
					"You've reached the submission limit for this conference.", Map.of("max", max)));
		}
		if (!problems.isEmpty()) {
			return view(form, problems, HttpStatus.BAD_REQUEST);
		}

		Submission saved = submissions.save(form.toSubmission(conference.requireId(), me.requireId(), now));
		metrics.submitted(saved);
		redirect.addFlashAttribute("submitted", saved.title());
		return new ModelAndView("redirect:/my/submissions");
	}

	private ModelAndView view(TalkForm form, List<Problem> problems, HttpStatus status) {
		Conference conference = conferences.current();
		Speaker me = signedIn.get();
		Instant now = clock.instant();
		var formats = Format.submittableFormats().stream()
			.map(f -> new CfpPage.FormatOption(f, f == Format.WORKSHOP
					? "Full day on " + WORKSHOP_DAY.format(conference.startsOn()) + ", 30 seats" : f.blurb()))
			.toList();
		var page = new CfpPage(conference, CfpBadge.withTime(conference, now, properties.cfp().closingSoonDays()), me, form,
				problems, formats,
				submissions.countByConferenceIdAndSpeakerIdAndStatusNot(conference.requireId(), me.requireId(), Status.WITHDRAWN),
				properties.cfp().maxSubmissionsPerSpeaker(),
				CLOSED_AT.format(conference.cfpClosesAt().atZone(conference.zone())),
				DAY.format(conference.cfpClosesAt().atZone(conference.zone()).toLocalDate().plusWeeks(4)));
		return new ModelAndView("pages/cfp", Map.of("page", page), status);
	}

	/** Turns validation errors into messages a speaker can act on, in form order. */
	private List<Problem> problems(BindingResult result, TalkForm form) {
		List<Problem> problems = new ArrayList<>();
		for (String field : List.of("title", "description", "track", "format", "level")) {
			FieldError error = result.getFieldError(field);
			if (error != null) {
				problems.add(problem(field, form));
			}
			else if (field.equals("format") && form.format() != null && !form.format().submittable()) {
				problems.add(new Problem("format", "REQUIRED", "Pick a format", "Choose a talk, a workshop, or a lightning talk.", Map.of()));
			}
		}
		return problems;
	}

	private Problem problem(String field, TalkForm form) {
		return switch (field) {
			case "title" -> form.titleLength() == 0
					? new Problem("title", "REQUIRED", "Title is missing", "Give your talk a title.", Map.of())
					: new Problem("title", "TOO_LONG", "Title is too long (%d of %d characters)".formatted(form.titleLength(), TalkForm.TITLE_MAX),
							"Keep it to %d characters or fewer.".formatted(TalkForm.TITLE_MAX), facts("max", TalkForm.TITLE_MAX, form.titleLength()));
			case "description" -> form.descriptionLength() > TalkForm.DESCRIPTION_MAX
					? new Problem("description", "TOO_LONG", "Description is too long (%,d of %,d characters)".formatted(form.descriptionLength(), TalkForm.DESCRIPTION_MAX),
							"Cut it to %,d characters or fewer.".formatted(TalkForm.DESCRIPTION_MAX), facts("max", TalkForm.DESCRIPTION_MAX, form.descriptionLength()))
					: new Problem("description", "TOO_SHORT", "Description is too short (%d of %d characters)".formatted(form.descriptionLength(), TalkForm.DESCRIPTION_MIN),
							"Too short. Write at least %d characters so reviewers can judge it.".formatted(TalkForm.DESCRIPTION_MIN), facts("min", TalkForm.DESCRIPTION_MIN, form.descriptionLength()));
			case "track" -> new Problem("track", "REQUIRED", "Pick a track", "Choose Spring, Java, or AI.", Map.of());
			case "format" -> new Problem("format", "REQUIRED", "Pick a format", "Choose a talk, a workshop, or a lightning talk.", Map.of());
			default -> new Problem("level", "REQUIRED", "Pick a level", "Who is this talk for?", Map.of());
		};
	}

	private static Map<String, Object> facts(String limit, int value, int actual) {
		Map<String, Object> facts = new LinkedHashMap<>();
		facts.put(limit, value);
		facts.put("actual", actual);
		return facts;
	}

}
