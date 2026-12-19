package com.airline.model;

import java.time.LocalDateTime;

/** A flight between countries: 15% tax + fixed $45 airport fee, passport required. */
public class InternationalFlight extends Flight {
    private static final double TAX_RATE = 0.15;
    private static final double AIRPORT_FEE = 45.0;

    public InternationalFlight(String flightNumber, Airline airline, String origin, String destination,
                               LocalDateTime departureTime, int durationMinutes, double baseFare,
                               int economySeats, int businessSeats, int firstClassSeats) {
        super(flightNumber, airline, origin, destination, departureTime, durationMinutes, baseFare,
                economySeats, businessSeats, firstClassSeats);
    }

    @Override
    public double calculateFare(Seat seat) {
        return round2(getBaseFare() * seat.getPriceMultiplier() * (1 + TAX_RATE) + AIRPORT_FEE);
    }

    @Override
    public boolean requiresPassport() {
        return true;
    }

    @Override
    public String getFlightType() {
        return "International";
    }

    @Override
    public String getDetails() {
        return "15% tax + $45 airport fee, passport required";
    }
}
