package com.airline.exception;

/** Thrown when a payment cannot be completed (declined card, not enough cash, bad input...). */
public class PaymentFailedException extends AirlineException {
    public PaymentFailedException(String reason) {
        super("Payment failed: " + reason);
    }
}
