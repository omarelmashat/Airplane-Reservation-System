package com.airline.model;

import java.time.LocalDateTime;

/** A chartered (tour-operator) flight: no taxes but a 25% charter service premium. */
public class CharterFlight extends Flight {
    private static final double CHARTER_PREMIUM = 0.25;

    public CharterFlight(String flightNumber, Airline airline, String origin, String destination,
                         LocalDateTime departureTime, int durationMinutes, double baseFare,
                         int economySeats, int businessSeats, int firstClassSeats) {
        super(flightNumber, airline, origin, destination, departureTime, durationMinutes, baseFare,
                economySeats, businessSeats, firstClassSeats);
    }

    @Override
    public double calculateFare(Seat seat) {
        return round2(getBaseFare() * seat.getPriceMultiplier() * (1 + CHARTER_PREMIUM));
    }

    @Override
    public String getFlightType() {
        return "Charter";
    }

    @Override
    public String getDetails() {
        return "25% charter premium, meal included";
    }
}
