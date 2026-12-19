package com.airline.exception;

/** Thrown when a booking or cancellation breaks a business rule (departed flight, no passport, ...). */
public class InvalidBookingException extends AirlineException {
    public InvalidBookingException(String reason) {
        super(reason);
    }
}
