package com.airline.model;

public class BusinessSeat extends Seat {
    public BusinessSeat(String seatNumber) {
        super(seatNumber);
    }

    @Override
    public double getPriceMultiplier() {
        return 2.2;
    }

    @Override
    public String getSeatClassName() {
        return "Business";
    }

    @Override
    public String getAmenities() {
        return "Extra legroom, lounge access, 2 checked bags";
    }
}
