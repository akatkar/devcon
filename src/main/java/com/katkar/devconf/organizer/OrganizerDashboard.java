package com.katkar.devconf.organizer;

import com.katkar.devconf.conference.CfpBadge;
import com.katkar.devconf.conference.Conference;
import com.katkar.devconf.speaker.Speaker;
import com.katkar.devconf.submission.Status;
import com.katkar.devconf.submission.Submission;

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
