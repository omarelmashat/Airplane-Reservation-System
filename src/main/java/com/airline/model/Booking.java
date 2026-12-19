package com.airline.model;

import com.airline.exception.InvalidBookingException;
import com.airline.util.IdGenerator;

import java.time.LocalDateTime;

/** A confirmed reservation tying together a passenger, a flight, a seat and a payment. Implements Payable. */
public class Booking implements Payable {
    private final String bookingId = IdGenerator.next("BK");
    private final Passenger passenger;
    private final Flight flight;
    private final Seat seat;
    private final double amountDue;
    private final Payment payment;
    private final LocalDateTime bookedAt;
    private BookingStatus status = BookingStatus.CONFIRMED;

    public Booking(Passenger passenger, Flight flight, Seat seat, double amountDue,
                   Payment payment, LocalDateTime bookedAt) {
        this.passenger = passenger;
        this.flight = flight;
        this.seat = seat;
        this.amountDue = amountDue;
        this.payment = payment;
        this.bookedAt = bookedAt;
    }

    @Override
    public double getAmountDue() {
        return amountDue;
    }

    /** Cancels the booking: frees the seat and refunds the payment. */
    public void cancel() throws InvalidBookingException {
        if (status == BookingStatus.CANCELLED) {
            throw new InvalidBookingException("Booking " + bookingId + " is already cancelled.");
        }
        seat.release();
        payment.refund();
        status = BookingStatus.CANCELLED;
    }

    public String getBookingId() {
        return bookingId;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public Flight getFlight() {
        return flight;
    }

    public Seat getSeat() {
        return seat;
    }

    public Payment getPayment() {
        return payment;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public LocalDateTime getBookedAt() {
        return bookedAt;
    }

    public String summary() {
        return "Booking " + bookingId + "\n"
                + "Passenger: " + passenger.getName() + "\n"
                + "Flight: " + flight + " (" + flight.getFlightType() + ")\n"
                + "Seat: " + seat + "\n"
                + "Paid: " + formatAmount() + " by " + payment.getMethodName();
    }

    @Override
    public String toString() {
        return bookingId + " - " + flight + " - seat " + seat.getSeatNumber() + " - " + status;
    }
}
