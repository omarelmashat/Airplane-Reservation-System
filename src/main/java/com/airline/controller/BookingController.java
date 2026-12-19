package com.airline.controller;

import com.airline.exception.AirlineException;
import com.airline.exception.PaymentFailedException;
import com.airline.model.Booking;
import com.airline.model.CashPayment;
import com.airline.model.CreditCardPayment;
import com.airline.model.Flight;
import com.airline.model.Passenger;
import com.airline.model.Payment;
import com.airline.model.WalletPayment;
import com.airline.service.ReservationService;

import java.util.List;

/** Sits between the booking screens (GUI) and the model: registering, booking, paying, cancelling. */
public class BookingController {
    public static final String[] PAYMENT_METHODS = {"Credit Card", "Cash", "Wallet"};

    private final ReservationService service;

    public BookingController(ReservationService service) {
        this.service = service;
    }

    public Passenger registerPassenger(String name, String email, String passport, boolean premium) {
        return service.registerPassenger(name, email, passport, premium);
    }

    /** Builds the Payment object matching the method the user picked (polymorphism: all are Payments). */
    public Payment createPayment(String method, String rawDetail) throws PaymentFailedException {
        String detail = rawDetail == null ? "" : rawDetail;
        try {
            switch (method) {
                case "Credit Card":
                    return new CreditCardPayment(detail);
                case "Cash":
                    return new CashPayment(Double.parseDouble(detail.trim()));
                case "Wallet":
                    return new WalletPayment(Double.parseDouble(detail.trim()));
                default:
                    throw new PaymentFailedException("unknown payment method " + method);
            }
        } catch (NumberFormatException e) {
            throw new PaymentFailedException("please enter the amount as a number");
        }
    }

    public Booking book(Passenger passenger, Flight flight, String seatNumber, String method, String detail)
            throws AirlineException {
        Payment payment = createPayment(method, detail);
        return service.bookSeat(passenger, flight, seatNumber, payment);
    }

    public Booking cancel(String bookingId) throws AirlineException {
        return service.cancelBooking(bookingId);
    }

    public List<Booking> getBookings() {
        return service.getBookings();
    }
}
