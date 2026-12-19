package com.airline;

import com.airline.controller.BookingController;
import com.airline.controller.FlightController;
import com.airline.controller.SortOption;
import com.airline.exception.EntityNotFoundException;
import com.airline.exception.InvalidBookingException;
import com.airline.exception.PaymentFailedException;
import com.airline.exception.SeatUnavailableException;
import com.airline.model.Booking;
import com.airline.model.BookingStatus;
import com.airline.model.Flight;
import com.airline.model.Passenger;
import com.airline.model.PaymentStatus;
import com.airline.model.CashPayment;
import com.airline.model.CreditCardPayment;
import com.airline.model.PremiumPassenger;
import com.airline.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservationServiceTest {
    private ReservationService service;
    private Flight luxor;        // domestic, base 100 -> economy fare 105.00
    private Flight dubai;        // international, base 200 -> economy fare 275.00
    private Flight departed;     // left one hour before "now"
    private Passenger alice;

    @BeforeEach
    void setUp() {
        service = TestFixtures.newService();
        luxor = TestFixtures.domestic("MS100", 100.0, TestFixtures.NOW.plusDays(2));
        dubai = TestFixtures.international("EK200", 200.0, TestFixtures.NOW.plusDays(3));
        departed = TestFixtures.domestic("MS001", 50.0, TestFixtures.NOW.minusHours(1));
        service.addFlight(luxor);
        service.addFlight(dubai);
        service.addFlight(departed);
        alice = service.registerPassenger("Alice", "alice@mail.com", "A1234567", false);
    }

    // ---- booking happy path -------------------------------------------------------------------------

    @Test
    void successfulBookingReservesTheSeatAndChargesTheFare() throws Exception {
        Booking booking = service.bookSeat(alice, luxor, "E1", new CashPayment(500));

        assertEquals(105.00, booking.getAmountDue(), 0.001);
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertTrue(luxor.findSeat("E1").isBooked());
        assertEquals(PaymentStatus.COMPLETED, booking.getPayment().getStatus());
        assertEquals(1, service.getBookings().size());
        assertEquals(1, service.getBookingsFor(alice).size());
    }

    @Test
    void premiumPassengerGetsTheDiscountAndBookingEarnsLoyaltyPoints() throws Exception {
        Passenger bob = service.registerPassenger("Bob", "bob@mail.com", "", true);
        assertTrue(bob instanceof PremiumPassenger);

        Booking booking = service.bookSeat(bob, luxor, "E1", new CashPayment(500));

        assertEquals(89.25, booking.getAmountDue(), 0.001);     // 105.00 - 15%
        assertEquals(8, bob.getLoyaltyPoints());                // 1 point per $10 spent
    }

    @Test
    void registeringTheSameEmailReturnsTheSamePassenger() {
        Passenger again = service.registerPassenger("Alice B.", "ALICE@mail.com", "", false);
        assertSame(alice, again);
        assertEquals(1, service.getPassengers().size());
    }

    // ---- exception handling -------------------------------------------------------------------------

    @Test
    void bookingAnAlreadyBookedSeatThrows() throws Exception {
        service.bookSeat(alice, luxor, "E1", new CashPayment(500));
        Passenger bob = service.registerPassenger("Bob", "bob@mail.com", "", false);

        assertThrows(SeatUnavailableException.class,
                () -> service.bookSeat(bob, luxor, "E1", new CashPayment(500)));
        assertEquals(1, service.getBookings().size());
    }

    @Test
    void failedPaymentReleasesTheSeatSoItIsNeverLost() throws Exception {
        assertThrows(PaymentFailedException.class,
                () -> service.bookSeat(alice, luxor, "E1", new CashPayment(10)));   // 10 < 105

        assertFalse(luxor.findSeat("E1").isBooked());
        assertTrue(service.getBookings().isEmpty());
    }

    @Test
    void declinedCardAlsoRollsBack() throws Exception {
        assertThrows(PaymentFailedException.class,
                () -> service.bookSeat(alice, luxor, "B1", new CreditCardPayment("4111111111110000")));
        assertFalse(luxor.findSeat("B1").isBooked());
        // the same seat can be bought straight afterwards with a working payment method
        service.bookSeat(alice, luxor, "B1", new CashPayment(1000));
        assertTrue(luxor.findSeat("B1").isBooked());
    }

    @Test
    void internationalFlightNeedsAPassport() {
        Passenger noPassport = service.registerPassenger("Carl", "carl@mail.com", "", false);
        InvalidBookingException e = assertThrows(InvalidBookingException.class,
                () -> service.bookSeat(noPassport, dubai, "E1", new CashPayment(1000)));
        assertTrue(e.getMessage().contains("passport"));
    }

    @Test
    void cannotBookAFlightThatAlreadyDeparted() {
        assertThrows(InvalidBookingException.class,
                () -> service.bookSeat(alice, departed, "E1", new CashPayment(1000)));
    }

    @Test
    void unknownSeatOrFlightThrowsEntityNotFound() {
        assertThrows(EntityNotFoundException.class,
                () -> service.bookSeat(alice, luxor, "Z99", new CashPayment(1000)));
        assertThrows(EntityNotFoundException.class, () -> service.findFlight("NOPE"));
        assertThrows(EntityNotFoundException.class, () -> service.findBooking("BK0"));
    }

    @Test
    void nullArgumentsAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.bookSeat(null, luxor, "E1", new CashPayment(100)));
    }

    // ---- cancellation -------------------------------------------------------------------------------

    @Test
    void cancellingFreesTheSeatAndRefundsThePayment() throws Exception {
        Booking booking = service.bookSeat(alice, luxor, "E1", new CashPayment(500));

        service.cancelBooking(booking.getBookingId());

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(PaymentStatus.REFUNDED, booking.getPayment().getStatus());
        assertFalse(luxor.findSeat("E1").isBooked());
    }

    @Test
    void cancellingTwiceThrows() throws Exception {
        Booking booking = service.bookSeat(alice, luxor, "E1", new CashPayment(500));
        service.cancelBooking(booking.getBookingId());
        assertThrows(InvalidBookingException.class, () -> service.cancelBooking(booking.getBookingId()));
    }

    // ---- searching, controllers ---------------------------------------------------------------------

    @Test
    void searchIgnoresCaseSkipsDepartedFlightsAndBlankMeansAny() {
        assertEquals(2, service.searchFlights("", "").size());          // luxor + dubai, not the departed one
        assertEquals(1, service.searchFlights("cairo", "LUX").size());
        assertEquals(0, service.searchFlights("Paris", "").size());
    }

    @Test
    void flightControllerReturnsFlightsSortedByTheChosenOption() {
        FlightController controller = new FlightController(service);

        List<Flight> byPrice = controller.getFlights("", "", SortOption.PRICE);
        assertEquals("MS100", byPrice.get(0).getFlightNumber());        // base 100 < base 200

        List<Flight> byDeparture = controller.getFlights("", "", SortOption.DEPARTURE);
        assertEquals("MS100", byDeparture.get(0).getFlightNumber());    // +2 days before +3 days
    }

    @Test
    void flightControllerCreatesTheRightSubclass() throws Exception {
        service.addAirline(TestFixtures.AIRLINE);
        FlightController controller = new FlightController(service);

        Flight created = controller.addFlight("Charter", "SM1", "MS", "Cairo", "Marsa Alam",
                TestFixtures.NOW.plusDays(5), 80, 60.0);

        assertEquals("Charter", created.getFlightType());
        assertThrows(IllegalArgumentException.class, () -> controller.addFlight("Rocket", "X1", "MS",
                "Cairo", "Mars", TestFixtures.NOW.plusDays(5), 80, 60.0));
        assertThrows(IllegalArgumentException.class, () -> controller.addFlight("Charter", "SM1", "MS",
                "Cairo", "Marsa Alam", TestFixtures.NOW.plusDays(5), 80, 60.0));     // duplicate number
        assertThrows(EntityNotFoundException.class, () -> controller.addFlight("Charter", "SM2", "ZZ",
                "Cairo", "Marsa Alam", TestFixtures.NOW.plusDays(5), 80, 60.0));     // unknown airline
    }

    @Test
    void bookingControllerBuildsPaymentsAndRejectsBadInput() throws Exception {
        BookingController controller = new BookingController(service);

        Booking viaCard = controller.book(alice, luxor, "E2", "Credit Card", "4111 1111 1111 1111");
        assertEquals("Credit Card", viaCard.getPayment().getMethodName());

        assertThrows(PaymentFailedException.class,
                () -> controller.book(alice, luxor, "E3", "Cash", "lots"));          // not a number
        assertThrows(PaymentFailedException.class,
                () -> controller.book(alice, luxor, "E3", "Bitcoin", "1"));          // unknown method
        assertFalse(luxor.findSeat("E3").isBooked());
    }
}
