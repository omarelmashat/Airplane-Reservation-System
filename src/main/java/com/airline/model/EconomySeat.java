package com.airline.model;

public class EconomySeat extends Seat {
    public EconomySeat(String seatNumber) {
        super(seatNumber);
    }

    @Override
    public double getPriceMultiplier() {
        return 1.0;
    }

    @Override
    public String getSeatClassName() {
        return "Economy";
    }

    @Override
    public String getAmenities() {
        return "Standard seat, 1 carry-on bag";
    }
}
