package com.katkar.devconf.conference;

import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Objects;

public record Conference(
        @Id @Nullable Long id,
        String name,
        String city,
        String venue,
        String timeZone,
        LocalDate startsOn,
        LocalDate endsOn,
        Instant cfpOpensAt,
        Instant cfpClosesAt) {

    /** The id of a saved row. It's only null before the first save. */
    public Long requireId() {
        return Objects.requireNonNull(id, "Conference isn't saved yet, so it has no id");
    }

    /** Every date and time on the site is shown in the conference's time zone. */
    public ZoneId zone() {
        return ZoneId.of(timeZone);
    }

    public Cfp cfp(Instant now) {
        if (now.isBefore(cfpOpensAt)) {
            return Cfp.NOT_OPEN;
        }
        return now.isBefore(cfpClosesAt) ? Cfp.OPEN : Cfp.CLOSED;
    }

}
