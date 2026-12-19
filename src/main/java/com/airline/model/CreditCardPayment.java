package com.airline.model;

import com.airline.exception.PaymentFailedException;

/**
 * Credit-card payment. The card number must be 16 digits. To make the demo easy, the simulated bank
 * DECLINES any card ending in 0000. Only the last four digits are ever exposed.
 */
public class CreditCardPayment extends Payment {
    private final String cardNumber;

    public CreditCardPayment(String cardNumber) {
        this.cardNumber = cardNumber == null ? "" : cardNumber.replaceAll("[\\s-]", "");
    }

    @Override
    protected void doProcess(double amount) throws PaymentFailedException {
        if (!cardNumber.matches("\\d{16}")) {
            throw new PaymentFailedException("card number must contain exactly 16 digits");
        }
        if (cardNumber.endsWith("0000")) {
            throw new PaymentFailedException("card was declined by the bank");
        }
    }

    public String getMaskedNumber() {
        if (cardNumber.length() < 4) {
            return "****";
        }
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }

    @Override
    public String getMethodName() {
        return "Credit Card";
    }
}
