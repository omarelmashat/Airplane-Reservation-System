package com.airline.model;

/** A premium member: always gets a flat 15% discount (or the loyalty discount if that is higher). */
public class PremiumPassenger extends Passenger {
    private static final double PREMIUM_DISCOUNT = 0.15;

    public PremiumPassenger(String id, String name, String email, String passportNumber) {
        super(id, name, email, passportNumber);
    }

    @Override
    public String getRole() {
        return "Premium Passenger";
    }

    @Override
    public double getDiscountRate() {
        return Math.max(PREMIUM_DISCOUNT, super.getDiscountRate());
    }
}
