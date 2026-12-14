package com.katkar.devcon.organizer;

import com.katkar.devcon.conference.CfpBadge;
import com.katkar.devcon.conference.Conference;
import com.katkar.devcon.speaker.Speaker;
import com.katkar.devcon.submission.Status;
import com.katkar.devcon.submission.Submission;

import java.util.List;

/**
 * What the organizer sees after logging in: how the call for papers is going, and the
 * talks that still need a decision.
 */
public record OrganizerDashboard(Conference conference, CfpBadge cfp, List<Count> counts, List<ToDecide> toDecide) {

	public record Count(Status status, String label, long count) {
	}

	/** A talk still in review, with who submitted it and when. */
	public record ToDecide(Submission submission, Speaker speaker, String submittedOn) {
	}

}
