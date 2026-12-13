package com.katkar.devconf.schedule;

import com.katkar.devconf.schedule.ScheduleView.Room;
import com.katkar.devconf.schedule.ScheduleView.Card;
import com.katkar.devconf.schedule.ScheduleView.Day;
import com.katkar.devconf.schedule.ScheduleView.Pause;
import com.katkar.devconf.schedule.ScheduleView.Plenary;
import com.katkar.devconf.schedule.ScheduleView.Row;
import com.katkar.devconf.schedule.ScheduleView.Slot;

import com.katkar.devconf.conference.Conference;
import com.katkar.devconf.submission.Format;
import com.katkar.devconf.submission.Track;
import jakarta.validation.constraints.Null;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

/**
 * Lays out one day of talks as rows of time slots and room columns.
 */
@Service
@RequiredArgsConstructor
class Schedule {

	private final Program program;

	private final ScheduleBreakRepository breaks;

	/** The main rooms, in column order. Video 10 moves this list into application.yaml. */
	private static final List<String> ROOMS = List.of("Main Hall", "Cuyahoga", "Erie");

	ScheduleView day(Conference conference, @Nullable LocalDate requested, @Nullable Track track,
					 @Nullable Format format) {
		ZoneId zone = conference.zone();
		List<ScheduledTalk> talks = program.talks(conference);
		List<ScheduleView.Day> days = days(conference, talks);
		LocalDate day = requested != null ? requested : defaultDay(days);
		if (days.stream().noneMatch(d -> d.date().equals(day))) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND,
					day + " isn't a day of " + conference.name());
		}

		List<ScheduledTalk> today = talks.stream().filter(t -> dayOf(t.session().startsAt(), zone).equals(day)).toList();
		List<ScheduleView.Room> rooms = rooms(today);
		List<Format> formats = today.stream()
			.map(t -> t.submission().format())
			.filter(f -> f != Format.KEYNOTE)
			.distinct()
			.sorted()
			.toList();

		// Talks that start together share a row. Breaks get their own row.
		Map<Instant, List<ScheduledTalk>> byStart = new TreeMap<>();
		today.forEach(t -> byStart.computeIfAbsent(t.session().startsAt(), _ -> new ArrayList<>()).add(t));
		List<Map.Entry<Instant, Row>> rows = new ArrayList<>();
		byStart.forEach((start, group) -> {
			Row row = row(group, rooms, track, format, zone);
			if (row != null) {
				rows.add(Map.entry(start, row));
			}
		});
		breaks.findByConferenceIdOrderByStartsAt(conference.requireId()).stream()
			.filter(b -> dayOf(b.startsAt(), zone).equals(day))
			.forEach(b -> rows.add(Map.entry(b.startsAt(), new Pause(Times.time(b.startsAt(), zone), Times.time(b.endsAt(), zone), b.label()))));
		rows.sort(Map.Entry.comparingByKey());

		String zoneName = Times.ZONE.format(day.atStartOfDay(zone));
		return new ScheduleView(conference.requireId(), days, day, zoneName, track, format, formats, rooms,
				rows.stream().map(Map.Entry::getValue).toList(), today.size());
	}

	private @Nullable Row row(List<ScheduledTalk> group, List<Room> rooms, @Nullable Track track,
			@Nullable Format format, ZoneId zone) {
		ScheduledTalk first = group.getFirst();
		String starts = Times.time(first.session().startsAt(), zone);
		String ends = Times.time(first.session().endsAt(), zone);
		if (first.submission().format() == Format.KEYNOTE) {
			return matches(first, track, format) ? new Plenary(starts, ends, card(first)) : null;
		}
		List<@Nullable Card> cells = new ArrayList<>();
		for (Room room : rooms) {
			cells.add(group.stream()
				.filter(t -> t.session().room().equals(room.name()) && matches(t, track, format))
				.findFirst()
				.map(Schedule::card)
				.orElse(null));
		}
		return cells.stream().allMatch(c -> c == null) ? null : new Slot(starts, ends, cells);
	}

	private static boolean matches(ScheduledTalk talk, @Nullable Track track, @Nullable Format format) {
		return (track == null || talk.submission().track() == track)
				&& (format == null || talk.submission().format() == format);
	}

	private static Card card(ScheduledTalk talk) {
		var s = talk.submission();
		return new Card(s.requireId(), s.title(), talk.speakerNames(), s.track(), s.format(), s.level(),
				talk.session().room());
	}

	/** The main rooms first, in order, then any room that only shows up in the data. */
	private List<Room> rooms(List<ScheduledTalk> today) {
		Map<String, Room> rooms = new LinkedHashMap<>();
		ROOMS.forEach(name -> rooms.put(name, new Room(name)));
		today.forEach(t -> rooms.putIfAbsent(t.session().room(), new Room(t.session().room())));
		return List.copyOf(rooms.values());
	}

	private static List<Day> days(Conference conference, List<ScheduledTalk> talks) {
		ZoneId zone = conference.zone();
		List<Day> days = new ArrayList<>();
		int conferenceDay = 0;
		for (LocalDate date = conference.startsOn(); !date.isAfter(conference.endsOn()); date = date.plusDays(1)) {
			LocalDate d = date;
			List<Format> formats = talks.stream()
				.filter(t -> dayOf(t.session().startsAt(), zone).equals(d))
				.map(t -> t.submission().format())
				.toList();
			boolean workshops = !formats.isEmpty() && formats.stream().allMatch(f -> f == Format.WORKSHOP);
			String caption = workshops ? "Workshops" : "Conference day " + (++conferenceDay);
			days.add(new Day(date, Times.DAY.format(date), Times.SHORT_DAY.format(date), caption));
		}
		return days;
	}

	private static LocalDate defaultDay(List<Day> days) {
		return days.stream()
			.filter(d -> !d.caption().equals("Workshops"))
			.findFirst()
			.or(() -> days.stream().findFirst())
			.map(Day::date)
			.orElseThrow();
	}

	private static LocalDate dayOf(Instant instant, ZoneId zone) {
		return instant.atZone(zone).toLocalDate();
	}

}
