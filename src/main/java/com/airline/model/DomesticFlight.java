package com.airline.model;

import java.time.LocalDateTime;

/** A flight inside one country: 5% domestic tax, no passport needed. */
public class DomesticFlight extends Flight {
    private static final double TAX_RATE = 0.05;

    public DomesticFlight(String flightNumber, Airline airline, String origin, String destination,
                          LocalDateTime departureTime, int durationMinutes, double baseFare,
                          int economySeats, int businessSeats, int firstClassSeats) {
        super(flightNumber, airline, origin, destination, departureTime, durationMinutes, baseFare,
                economySeats, businessSeats, firstClassSeats);
    }

    @Override
    public double calculateFare(Seat seat) {
        return round2(getBaseFare() * seat.getPriceMultiplier() * (1 + TAX_RATE));
    }

    @Override
    public String getFlightType() {
        return "Domestic";
    }

    @Override
    public String getDetails() {
        return "5% domestic tax, no passport needed";
    }
}
