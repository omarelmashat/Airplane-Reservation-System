package com.airline.service;

import com.airline.model.Airline;
import com.airline.model.CharterFlight;
import com.airline.model.DomesticFlight;
import com.airline.model.InternationalFlight;

import java.time.LocalDateTime;

/** Loads demo data. All departures are relative to "now", so the demo never contains expired flights. */
public final class SampleData {
    private SampleData() {
    }

    public static void load(ReservationService service) {
        Airline egyptAir = new Airline("MS", "EgyptAir");
        Airline airCairo = new Airline("SM", "Air Cairo");
        Airline emirates = new Airline("EK", "Emirates");
        Airline lufthansa = new Airline("LH", "Lufthansa");
        Airline saudia = new Airline("SV", "Saudia");
        for (Airline a : new Airline[]{egyptAir, airCairo, emirates, lufthansa, saudia}) {
            service.addAirline(a);
        }

        LocalDateTime base = service.now().plusDays(1).withHour(6).withMinute(0).withSecond(0).withNano(0);

        service.addFlight(new DomesticFlight("MS101", egyptAir, "Cairo", "Hurghada",
                base.plusHours(2), 70, 85.0, 24, 6, 2));
        service.addFlight(new DomesticFlight("MS205", egyptAir, "Cairo", "Luxor",
                base.plusDays(1).plusHours(5), 75, 70.0, 24, 6, 2));
        service.addFlight(new DomesticFlight("SM330", airCairo, "Cairo", "Sharm El Sheikh",
                base.plusHours(9), 65, 95.0, 24, 6, 0));
        service.addFlight(new DomesticFlight("MS412", egyptAir, "Alexandria", "Aswan",
                base.plusDays(2).plusHours(3), 110, 120.0, 18, 4, 2));
        service.addFlight(new InternationalFlight("EK928", emirates, "Cairo", "Dubai",
                base.plusHours(14), 225, 260.0, 30, 10, 4));
        service.addFlight(new InternationalFlight("LH581", lufthansa, "Cairo", "Frankfurt",
                base.plusDays(1).plusHours(8), 270, 340.0, 30, 10, 4));
        service.addFlight(new InternationalFlight("SV302", saudia, "Cairo", "Jeddah",
                base.plusDays(2).plusHours(1), 135, 180.0, 30, 8, 2));
        service.addFlight(new InternationalFlight("MS777", egyptAir, "Cairo", "London",
                base.plusDays(3).plusHours(6), 285, 390.0, 30, 10, 4));
        service.addFlight(new CharterFlight("SM901", airCairo, "Cairo", "Sharm El Sheikh",
                base.plusDays(1).plusHours(4), 65, 60.0, 40, 0, 0));
        service.addFlight(new CharterFlight("SM945", airCairo, "Cairo", "Marsa Alam",
                base.plusDays(4).plusHours(2), 80, 75.0, 40, 0, 0));
    }
}
