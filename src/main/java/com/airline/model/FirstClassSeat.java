package com.airline.model;

public class FirstClassSeat extends Seat {
    public FirstClassSeat(String seatNumber) {
        super(seatNumber);
    }

    @Override
    public double getPriceMultiplier() {
        return 3.5;
    }

    @Override
    public String getSeatClassName() {
        return "First";
    }

    @Override
    public String getAmenities() {
        return "Flat bed, private suite, chauffeur transfer, 3 checked bags";
    }
}
