package com.airline.model;

import com.airline.exception.PaymentFailedException;

/** Pays from a prepaid wallet balance; the balance is reduced when the payment succeeds. */
public class WalletPayment extends Payment {
    private double balance;

    public WalletPayment(double balance) {
        this.balance = balance;
    }

    @Override
    protected void doProcess(double amount) throws PaymentFailedException {
        if (balance < amount) {
            throw new PaymentFailedException(String.format(
                    "wallet balance %.2f is lower than %.2f", balance, amount));
        }
        balance -= amount;
    }

    public double getBalance() {
        return balance;
    }

    @Override
    public String getMethodName() {
        return "Wallet";
    }
}
