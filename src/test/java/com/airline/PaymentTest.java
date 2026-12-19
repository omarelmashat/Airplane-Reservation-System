package com.airline;

import com.airline.exception.PaymentFailedException;
import com.airline.model.CashPayment;
import com.airline.model.CreditCardPayment;
import com.airline.model.Payment;
import com.airline.model.PaymentStatus;
import com.airline.model.WalletPayment;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaymentTest {

    @Test
    void validCardCompletesAndOnlyExposesLastFourDigits() throws Exception {
        CreditCardPayment payment = new CreditCardPayment("4111 1111 1111 1234");
        payment.process(250.0);
        assertEquals(PaymentStatus.COMPLETED, payment.getStatus());
        assertEquals(250.0, payment.getAmountPaid(), 0.001);
        assertEquals("**** **** **** 1234", payment.getMaskedNumber());
    }

    @Test
    void shortCardNumberIsRejected() {
        Payment payment = new CreditCardPayment("1234");
        assertThrows(PaymentFailedException.class, () -> payment.process(100));
        assertEquals(PaymentStatus.FAILED, payment.getStatus());
    }

    @Test
    void cardEndingIn0000IsDeclinedByTheBank() {
        Payment payment = new CreditCardPayment("4111111111110000");
        PaymentFailedException e = assertThrows(PaymentFailedException.class, () -> payment.process(100));
        assertTrue(e.getMessage().contains("declined"));
    }

    @Test
    void cashMustCoverTheAmount() throws Exception {
        assertThrows(PaymentFailedException.class, () -> new CashPayment(50).process(100));

        CashPayment enough = new CashPayment(120);
        enough.process(100);
        assertEquals(20.0, enough.getChange(100), 0.001);
        assertEquals(PaymentStatus.COMPLETED, enough.getStatus());
    }

    @Test
    void walletBalanceIsReducedOnlyOnSuccess() throws Exception {
        WalletPayment wallet = new WalletPayment(300);
        wallet.process(100);
        assertEquals(200.0, wallet.getBalance(), 0.001);

        WalletPayment poor = new WalletPayment(10);
        assertThrows(PaymentFailedException.class, () -> poor.process(100));
        assertEquals(10.0, poor.getBalance(), 0.001);
    }

    @Test
    void nonPositiveAmountsAreRejected() {
        assertThrows(PaymentFailedException.class, () -> new CashPayment(100).process(0));
        assertThrows(PaymentFailedException.class, () -> new CashPayment(100).process(-5));
    }

    @Test
    void onlyCompletedPaymentsCanBeRefunded() throws Exception {
        Payment payment = new CashPayment(100);
        payment.refund();                                    // still PENDING: nothing happens
        assertEquals(PaymentStatus.PENDING, payment.getStatus());

        payment.process(60);
        payment.refund();
        assertEquals(PaymentStatus.REFUNDED, payment.getStatus());
    }
}
