package com.airline.model;

import com.airline.exception.EntityNotFoundException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Abstract superclass of all flights. The BOLD entity of the project: flights are sorted with GenericSorter.
 * <ul>
 *   <li>implements Reservable (interface)</li>
 *   <li>implements Comparable&lt;Flight&gt; - natural order = cheapest base fare first</li>
 *   <li>calculateFare(), getFlightType(), getDetails() are abstract: each subclass decides (polymorphism)</li>
 * </ul>
 */
public abstract class Flight implements Comparable<Flight>, Reservable {
    private final String flightNumber;
    private final Airline airline;
    private final String origin;
    private final String destination;
    private final LocalDateTime departureTime;
    private final int durationMinutes;
    private final double baseFare;
    private final List<Seat> seats = new ArrayList<>();

    protected Flight(String flightNumber, Airline airline, String origin, String destination,
                     LocalDateTime departureTime, int durationMinutes, double baseFare,
                     int economySeats, int businessSeats, int firstClassSeats) {
        if (flightNumber == null || flightNumber.isBlank()) {
            throw new IllegalArgumentException("Flight number must not be empty");
        }
        if (airline == null) {
            throw new IllegalArgumentException("Airline must not be null");
        }
        if (origin == null || origin.isBlank() || destination == null || destination.isBlank()) {
            throw new IllegalArgumentException("Origin and destination must not be empty");
        }
        if (origin.trim().equalsIgnoreCase(destination.trim())) {
            throw new IllegalArgumentException("Origin and destination must be different");
        }
        if (departureTime == null) {
            throw new IllegalArgumentException("Departure time must not be null");
        }
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Duration must be positive");
        }
        if (baseFare <= 0) {
            throw new IllegalArgumentException("Base fare must be positive");
        }
        if (economySeats < 0 || businessSeats < 0 || firstClassSeats < 0
                || economySeats + businessSeats + firstClassSeats == 0) {
            throw new IllegalArgumentException("A flight needs at least one seat");
        }
        this.flightNumber = flightNumber.trim().toUpperCase();
        this.airline = airline;
        this.origin = origin.trim();
        this.destination = destination.trim();
        this.departureTime = departureTime;
        this.durationMinutes = durationMinutes;
        this.baseFare = baseFare;
        for (int i = 1; i <= firstClassSeats; i++) {
            seats.add(new FirstClassSeat("F" + i));
        }
        for (int i = 1; i <= businessSeats; i++) {
            seats.add(new BusinessSeat("B" + i));
        }
        for (int i = 1; i <= economySeats; i++) {
            seats.add(new EconomySeat("E" + i));
        }
    }

    // ---- polymorphic behaviour, defined by each subclass -------------------------------------------

    /** Final price (taxes and fees included) for the given seat, before any passenger discount. */
    public abstract double calculateFare(Seat seat);

    public abstract String getFlightType();

    /** Short description of what is special about this kind of flight. */
    public abstract String getDetails();

    /** International flights need a passport; domestic and charter flights do not. */
    public boolean requiresPassport() {
        return false;
    }

    // ---- seats --------------------------------------------------------------------------------------

    public List<Seat> getSeats() {
        return Collections.unmodifiableList(seats);
    }

    public Seat findSeat(String seatNumber) throws EntityNotFoundException {
        for (Seat seat : seats) {
            if (seat.getSeatNumber().equalsIgnoreCase(seatNumber == null ? "" : seatNumber.trim())) {
                return seat;
            }
        }
        throw new EntityNotFoundException("Seat", seatNumber);
    }

    public List<Seat> getAvailableSeats() {
        List<Seat> free = new ArrayList<>();
        for (Seat seat : seats) {
            if (!seat.isBooked()) {
                free.add(seat);
            }
        }
        return free;
    }

    @Override
    public int getAvailableSeatCount() {
        return getAvailableSeats().size();
    }

    // ---- getters ------------------------------------------------------------------------------------

    public String getFlightNumber() {
        return flightNumber;
    }

    public Airline getAirline() {
        return airline;
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public LocalDateTime getArrivalTime() {
        return departureTime.plusMinutes(durationMinutes);
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public double getBaseFare() {
        return baseFare;
    }

    /** Cheapest possible fare on this flight: an Economy seat. */
    public double getStartingFare() {
        return calculateFare(new EconomySeat("E0"));
    }

    protected static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    /** Natural ordering: cheapest base fare first, flight number breaks ties. */
    @Override
    public int compareTo(Flight other) {
        int byFare = Double.compare(baseFare, other.baseFare);
        return byFare != 0 ? byFare : flightNumber.compareTo(other.flightNumber);
    }

    @Override
    public String toString() {
        return flightNumber + " " + origin + " -> " + destination;
    }
}
