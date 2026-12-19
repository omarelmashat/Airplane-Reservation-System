package com.airline.model;

import com.airline.exception.PaymentFailedException;
import com.airline.util.IdGenerator;

/**
 * Abstract payment. process() is a TEMPLATE METHOD: the common steps (validation, status tracking)
 * live here and are final; the method-specific step doProcess() is implemented by each subclass.
 */
public abstract class Payment {
    private final String paymentId = IdGenerator.next("PAY");
    private double amountPaid;
    private PaymentStatus status = PaymentStatus.PENDING;

    public final void process(double amount) throws PaymentFailedException {
        if (amount <= 0) {
            status = PaymentStatus.FAILED;
            throw new PaymentFailedException("amount must be positive");
        }
        try {
            doProcess(amount);
        } catch (PaymentFailedException e) {
            status = PaymentStatus.FAILED;
            throw e;
        }
        amountPaid = amount;
        status = PaymentStatus.COMPLETED;
    }

    /** Method-specific part of the payment. Throw PaymentFailedException to reject it. */
    protected abstract void doProcess(double amount) throws PaymentFailedException;

    public abstract String getMethodName();

    public void refund() {
        if (status == PaymentStatus.COMPLETED) {
            status = PaymentStatus.REFUNDED;
        }
    }

    public String getPaymentId() {
        return paymentId;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public PaymentStatus getStatus() {
        return status;
    }
}
