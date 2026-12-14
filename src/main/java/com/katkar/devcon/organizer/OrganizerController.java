package com.katkar.devcon.organizer;

import com.katkar.devcon.DevConProperties;
import com.katkar.devcon.conference.CfpBadge;
import com.katkar.devcon.conference.Conference;
import com.katkar.devcon.conference.Conferences;
import com.katkar.devcon.github.GitHubSync;
import com.katkar.devcon.github.SyncResult;
import com.katkar.devcon.speaker.SpeakerRepository;
import com.katkar.devcon.submission.Status;
import com.katkar.devcon.submission.Submission;
import com.katkar.devcon.submission.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Clock;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * The organizer's dashboard. SecurityConfig limits everything under /organizer to the
 * ORGANIZER role.
 */
@Controller
@RequiredArgsConstructor
class OrganizerController {

	private static final DateTimeFormatter SUBMITTED_ON = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);

	private final Conferences conferences;
	private final SubmissionRepository submissions;
	private final SpeakerRepository speakers;
	private final DevConProperties properties;
	private final Clock clock;
	private final GitHubSync gitHubSync;

	@GetMapping("/organizer")
	String dashboard(Model model) {
		Conference conference = conferences.current();
		Long id = conference.requireId();
		List<OrganizerDashboard.Count> counts = List.of(
				count(id, Status.SUBMITTED, "Need a decision"), count(id, Status.ACCEPTED, "Accepted"),
				count(id, Status.REJECTED, "Rejected"), count(id, Status.WITHDRAWN, "Withdrawn"));
		List<OrganizerDashboard.ToDecide> toDecide = submissions
			.findByConferenceIdAndStatusOrderBySubmittedAt(id, Status.SUBMITTED)
			.stream()
			.map(s -> new OrganizerDashboard.ToDecide(s,
					speakers.findById(s.speakerId()).orElseThrow(),
					SUBMITTED_ON.format(s.submittedAt().atZone(conference.zone()))))
			.toList();
		model.addAttribute("dashboard", new OrganizerDashboard(conference,
				CfpBadge.withTime(conference, clock.instant(), properties.cfp().closingSoonDays()), counts, toDecide));
		return "pages/organizer";
	}

	@PostMapping("/organizer/submissions/{id}/accept")
	String accept(@PathVariable Long id, RedirectAttributes redirect) {
		return decide(id, Status.ACCEPTED, "Accepted", redirect);
	}

	@PostMapping("/organizer/submissions/{id}/reject")
	String reject(@PathVariable Long id, RedirectAttributes redirect) {
		return decide(id, Status.REJECTED, "Rejected", redirect);
	}

	@PostMapping("/organizer/github/refresh")
	String refreshFromGitHub(@RequestParam SyncResult.Mode mode, RedirectAttributes redirect) {
		redirect.addFlashAttribute("sync", gitHubSync.refresh(mode));
		return "redirect:/organizer";
	}

	private String decide(Long id, Status decision, String verb, RedirectAttributes redirect) {
		Submission submission = submissions.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		if (submission.status() != Status.SUBMITTED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "This talk already has a decision");
		}
		submissions.save(submission.decide(decision));
		redirect.addFlashAttribute("decided", verb + ": " + submission.title());
		return "redirect:/organizer";
	}

	private OrganizerDashboard.Count count(Long conferenceId, Status status, String label) {
		return new OrganizerDashboard.Count(status, label, submissions.countByConferenceIdAndStatus(conferenceId, status));
	}

}
