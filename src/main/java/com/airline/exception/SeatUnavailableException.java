package com.airline.exception;

/** Thrown when a seat is already booked. */
public class SeatUnavailableException extends AirlineException {
    private final String seatNumber;

    public SeatUnavailableException(String seatNumber) {
        super("Seat " + seatNumber + " is already booked. Please choose another seat.");
        this.seatNumber = seatNumber;
    }

    public String getSeatNumber() {
        return seatNumber;
    }
}
