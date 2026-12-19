package com.airline.model;

import com.airline.exception.PaymentFailedException;

/** Cash paid at the counter: fails if the cash handed over is less than the amount due. */
public class CashPayment extends Payment {
    private final double cashTendered;

    public CashPayment(double cashTendered) {
        this.cashTendered = cashTendered;
    }

    @Override
    protected void doProcess(double amount) throws PaymentFailedException {
        if (cashTendered < amount) {
            throw new PaymentFailedException(String.format(
                    "insufficient cash (%.2f given, %.2f required)", cashTendered, amount));
        }
    }

    public double getChange(double amount) {
        return Math.max(0, cashTendered - amount);
    }

    @Override
    public String getMethodName() {
        return "Cash";
    }
}
