package com.katkar.devconf.schedule;

import com.katkar.devconf.submission.Format;
import com.katkar.devconf.submission.Level;
import com.katkar.devconf.submission.Track;
import org.jspecify.annotations.Nullable;

import java.time.LocalDate;
import java.util.List;

/**
 * One day of the schedule, ready to render.
 */
public record ScheduleView(
		Long conferenceId,
		List<Day> days,
		LocalDate day,
		String zoneName,
		@Nullable Track track,
		@Nullable Format format,
		List<Format> formats,
		List<Room> rooms,
		List<Row> rows,
		int sessionCount) {

	/** False when the filters leave nothing but breaks. */
	public boolean hasSessions() {
		return rows.stream().anyMatch(row -> !(row instanceof Pause));
	}

	/** A link to this page with other filters. Null means "all". */
	public String link(LocalDate day, @Nullable Track track, @Nullable Format format) {
		StringBuilder url = new StringBuilder("/schedule?day=").append(day);
		if (track != null) {
			url.append("&track=").append(track.name());
		}
		if (format != null) {
			url.append("&format=").append(format.name());
		}
		return url.toString();
	}

	public record Day(LocalDate date, String label, String shortLabel, String caption) {
	}

	public sealed interface Row permits Slot, Plenary, Pause {

		String startsAt();

		String endsAt();

	}

	/** Talks side by side, one cell per room. A null cell is an empty room. */
	public record Slot(String startsAt, String endsAt, List<@Nullable Card> cells) implements Row {
	}

	/** A keynote across every room. */
	public record Plenary(String startsAt, String endsAt, Card card) implements Row {
	}

	/** A coffee or lunch break across every room. */
	public record Pause(String startsAt, String endsAt, String label) implements Row {
	}

	/** A room column, in the order the rooms appear on the page. */
	public record Room(String name) {
	}

	public record Card(Long talkId, String title, String speaker, Track track, Format format, Level level, String room) {
	}

}
