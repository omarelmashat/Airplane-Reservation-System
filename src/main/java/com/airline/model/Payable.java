package com.airline.model;

/** Interface: anything that has an amount of money due (e.g. a Booking). */
public interface Payable {
    double getAmountDue();

    default String formatAmount() {
        return String.format("$%.2f", getAmountDue());
    }
}
