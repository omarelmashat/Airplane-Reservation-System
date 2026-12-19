package com.airline.model;

import com.airline.exception.SeatUnavailableException;

/**
 * Abstract superclass of every seat. Subclasses decide the price multiplier, class name and amenities
 * (polymorphism); the booked flag is private and can only change through reserve()/release() (encapsulation).
 */
public abstract class Seat {
    private final String seatNumber;
    private boolean booked;

    protected Seat(String seatNumber) {
        if (seatNumber == null || seatNumber.isBlank()) {
            throw new IllegalArgumentException("Seat number must not be empty");
        }
        this.seatNumber = seatNumber.trim().toUpperCase();
    }

    /** Factor applied to the flight's base fare. */
    public abstract double getPriceMultiplier();

    public abstract String getSeatClassName();

    public abstract String getAmenities();

    public String getSeatNumber() {
        return seatNumber;
    }

    public boolean isBooked() {
        return booked;
    }

    public void reserve() throws SeatUnavailableException {
        if (booked) {
            throw new SeatUnavailableException(seatNumber);
        }
        booked = true;
    }

    public void release() {
        booked = false;
    }

    @Override
    public String toString() {
        return seatNumber + " (" + getSeatClassName() + ")";
    }
}
