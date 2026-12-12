package com.katkar.devconf.conference;

import org.springframework.data.annotation.Id;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public record Conference(
        @Id Long id,
        String name,
        String city,
        String venue,
        String timeZone,
        LocalDate startsOn,
        LocalDate endsOn,
        Instant cfpOpensAt,
        Instant cfpClosesAt) {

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
