package com.airline.model;

/** A normal passenger. Earns loyalty points; 500 points = 5% discount, 1000 points = 10%. */
public class Passenger extends Person {
    private String passportNumber;
    private int loyaltyPoints;

    public Passenger(String id, String name, String email, String passportNumber) {
        super(id, name, email);
        this.passportNumber = passportNumber == null ? "" : passportNumber.trim();
    }

    @Override
    public String getRole() {
        return "Passenger";
    }

    @Override
    public double getDiscountRate() {
        if (loyaltyPoints >= 1000) {
            return 0.10;
        }
        if (loyaltyPoints >= 500) {
            return 0.05;
        }
        return 0.0;
    }

    public String getPassportNumber() {
        return passportNumber;
    }

    public void setPassportNumber(String passportNumber) {
        this.passportNumber = passportNumber == null ? "" : passportNumber.trim();
    }

    public boolean hasPassport() {
        return !passportNumber.isEmpty();
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public void addLoyaltyPoints(int points) {
        if (points < 0) {
            throw new IllegalArgumentException("Points cannot be negative");
        }
        loyaltyPoints += points;
    }
}
