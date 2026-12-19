package com.airline.service;

import com.airline.exception.AirlineException;
import com.airline.exception.EntityNotFoundException;
import com.airline.exception.InvalidBookingException;
import com.airline.exception.PaymentFailedException;
import com.airline.model.Airline;
import com.airline.model.Booking;
import com.airline.model.BookingStatus;
import com.airline.model.Flight;
import com.airline.model.Passenger;
import com.airline.model.Payment;
import com.airline.model.PremiumPassenger;
import com.airline.model.Seat;
import com.airline.util.IdGenerator;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The "brain" of the system: owns all data and enforces every business rule.
 * Takes a Clock so tests can freeze time.
 */
public class ReservationService {
    private final Clock clock;
    private final Map<String, Airline> airlines = new LinkedHashMap<>();
    private final Map<String, Flight> flights = new LinkedHashMap<>();
    private final Map<String, Passenger> passengers = new LinkedHashMap<>();
    private final Map<String, Booking> bookings = new LinkedHashMap<>();

    public ReservationService() {
        this(Clock.systemDefaultZone());
    }

    public ReservationService(Clock clock) {
        this.clock = clock;
    }

    public LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    // ---- airlines & flights -------------------------------------------------------------------------

    public void addAirline(Airline airline) {
        airlines.put(airline.getCode(), airline);
    }

    public List<Airline> getAirlines() {
        return new ArrayList<>(airlines.values());
    }

    public Airline findAirline(String code) throws EntityNotFoundException {
        Airline airline = airlines.get(code == null ? "" : code.trim().toUpperCase());
        if (airline == null) {
            throw new EntityNotFoundException("Airline", code);
        }
        return airline;
    }

    public void addFlight(Flight flight) {
        if (flights.containsKey(flight.getFlightNumber())) {
            throw new IllegalArgumentException("Flight " + flight.getFlightNumber() + " already exists");
        }
        flights.put(flight.getFlightNumber(), flight);
    }

    public List<Flight> getFlights() {
        return new ArrayList<>(flights.values());
    }

    public Flight findFlight(String flightNumber) throws EntityNotFoundException {
        Flight flight = flights.get(flightNumber == null ? "" : flightNumber.trim().toUpperCase());
        if (flight == null) {
            throw new EntityNotFoundException("Flight", flightNumber);
        }
        return flight;
    }

    /** Upcoming flights whose origin/destination contain the given text (blank = any). */
    public List<Flight> searchFlights(String origin, String destination) {
        List<Flight> result = new ArrayList<>();
        for (Flight flight : flights.values()) {
            if (flight.getDepartureTime().isAfter(now())
                    && matches(flight.getOrigin(), origin)
                    && matches(flight.getDestination(), destination)) {
                result.add(flight);
            }
        }
        return result;
    }

    private static boolean matches(String value, String filter) {
        return filter == null || filter.isBlank()
                || value.toLowerCase().contains(filter.trim().toLowerCase());
    }

    // ---- passengers ---------------------------------------------------------------------------------

    /** Registers a passenger; if the e-mail is already known the existing passenger is returned. */
    public Passenger registerPassenger(String name, String email, String passport, boolean premium) {
        String key = email == null ? "" : email.trim().toLowerCase();
        Passenger existing = passengers.get(key);
        if (existing != null) {
            if (passport != null && !passport.isBlank()) {
                existing.setPassportNumber(passport);
            }
            return existing;
        }
        String id = IdGenerator.next("P");
        Passenger passenger = premium
                ? new PremiumPassenger(id, name, email, passport)
                : new Passenger(id, name, email, passport);
        passengers.put(passenger.getEmail(), passenger);
        return passenger;
    }

    public List<Passenger> getPassengers() {
        return new ArrayList<>(passengers.values());
    }

    // ---- bookings -----------------------------------------------------------------------------------

    /**
     * Books a seat. Order of work: validate -> reserve seat -> charge payment -> create booking.
     * If the payment fails the seat is released again (rollback) so it is never lost.
     */
    public Booking bookSeat(Passenger passenger, Flight flight, String seatNumber, Payment payment)
            throws AirlineException {
        if (passenger == null || flight == null || payment == null) {
            throw new IllegalArgumentException("passenger, flight and payment are required");
        }
        if (!flight.getDepartureTime().isAfter(now())) {
            throw new InvalidBookingException("Flight " + flight.getFlightNumber() + " has already departed.");
        }
        if (flight.requiresPassport() && !passenger.hasPassport()) {
            throw new InvalidBookingException("International flights require a passport number.");
        }
        Seat seat = flight.findSeat(seatNumber);   // may throw EntityNotFoundException
        seat.reserve();                            // may throw SeatUnavailableException
        try {
            double due = Math.round(flight.calculateFare(seat) * (1 - passenger.getDiscountRate()) * 100.0) / 100.0;
            payment.process(due);                  // may throw PaymentFailedException
            Booking booking = new Booking(passenger, flight, seat, due, payment, now());
            bookings.put(booking.getBookingId(), booking);
            passenger.addLoyaltyPoints((int) (due / 10));
            return booking;
        } catch (PaymentFailedException | RuntimeException e) {
            seat.release();                        // rollback: the seat is free again
            throw e;
        }
    }

    public Booking cancelBooking(String bookingId) throws AirlineException {
        Booking booking = findBooking(bookingId);
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new InvalidBookingException("Booking " + booking.getBookingId() + " is already cancelled.");
        }
        if (!booking.getFlight().getDepartureTime().isAfter(now())) {
            throw new InvalidBookingException("Cannot cancel: the flight has already departed.");
        }
        booking.cancel();
        return booking;
    }

    public Booking findBooking(String bookingId) throws EntityNotFoundException {
        Booking booking = bookings.get(bookingId == null ? "" : bookingId.trim().toUpperCase());
        if (booking == null) {
            throw new EntityNotFoundException("Booking", bookingId);
        }
        return booking;
    }

    public List<Booking> getBookings() {
        return new ArrayList<>(bookings.values());
    }

    public List<Booking> getBookingsFor(Passenger passenger) {
        List<Booking> result = new ArrayList<>();
        for (Booking booking : bookings.values()) {
            if (booking.getPassenger() == passenger) {
                result.add(booking);
            }
        }
        return result;
    }
}
