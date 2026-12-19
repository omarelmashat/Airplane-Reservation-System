package com.airline;

import com.airline.model.Airline;
import com.airline.model.DomesticFlight;
import com.airline.model.Flight;
import com.airline.model.InternationalFlight;
import com.airline.service.ReservationService;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** Shared helpers: a frozen clock (so tests never depend on today's date) and ready-made flights. */
final class TestFixtures {
    static final Airline AIRLINE = new Airline("MS", "EgyptAir");
    /** "Now" in every test: 20 Dec 2026, 10:00. */
    static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 20, 10, 0);
    static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-20T10:00:00Z"), ZoneId.of("UTC"));

    private TestFixtures() {
    }

    static ReservationService newService() {
        return new ReservationService(CLOCK);
    }

    static Flight domestic(String number, double baseFare, LocalDateTime departure) {
        return new DomesticFlight(number, AIRLINE, "Cairo", "Luxor", departure, 75, baseFare, 4, 2, 1);
    }

    static Flight international(String number, double baseFare, LocalDateTime departure) {
        return new InternationalFlight(number, AIRLINE, "Cairo", "Dubai", departure, 225, baseFare, 4, 2, 1);
    }
}
