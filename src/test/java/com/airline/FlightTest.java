package com.airline;

import com.airline.exception.EntityNotFoundException;
import com.airline.exception.SeatUnavailableException;
import com.airline.model.BusinessSeat;
import com.airline.model.CharterFlight;
import com.airline.model.DomesticFlight;
import com.airline.model.EconomySeat;
import com.airline.model.FirstClassSeat;
import com.airline.model.Flight;
import com.airline.model.InternationalFlight;
import com.airline.model.Seat;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightTest {

    @Test
    void sameSeatCostsDifferentAmountOnEachFlightType() {
        Seat economy = new EconomySeat("E1");
        Flight domestic = new DomesticFlight("D1", TestFixtures.AIRLINE, "Cairo", "Luxor",
                TestFixtures.NOW.plusDays(2), 75, 100.0, 1, 0, 0);
        Flight international = new InternationalFlight("I1", TestFixtures.AIRLINE, "Cairo", "Dubai",
                TestFixtures.NOW.plusDays(2), 225, 100.0, 1, 0, 0);
        Flight charter = new CharterFlight("C1", TestFixtures.AIRLINE, "Cairo", "Marsa Alam",
                TestFixtures.NOW.plusDays(2), 80, 100.0, 1, 0, 0);

        assertEquals(105.00, domestic.calculateFare(economy), 0.001);       // +5% tax
        assertEquals(160.00, international.calculateFare(economy), 0.001);  // +15% tax + $45 fee
        assertEquals(125.00, charter.calculateFare(economy), 0.001);        // +25% charter premium
    }

    @Test
    void seatClassMultipliesTheFare() {
        Flight flight = TestFixtures.domestic("D2", 100.0, TestFixtures.NOW.plusDays(1));
        assertEquals(105.0, flight.calculateFare(new EconomySeat("E1")), 0.001);
        assertEquals(231.0, flight.calculateFare(new BusinessSeat("B1")), 0.001);   // 100 * 2.2 * 1.05
        assertEquals(367.5, flight.calculateFare(new FirstClassSeat("F1")), 0.001); // 100 * 3.5 * 1.05
    }

    @Test
    void onlyInternationalFlightsRequireAPassport() {
        assertFalse(TestFixtures.domestic("D3", 50, TestFixtures.NOW.plusDays(1)).requiresPassport());
        assertTrue(TestFixtures.international("I3", 50, TestFixtures.NOW.plusDays(1)).requiresPassport());
    }

    @Test
    void naturalOrderIsCheapestBaseFareFirstThenFlightNumber() {
        Flight cheap = TestFixtures.domestic("D5", 50, TestFixtures.NOW.plusDays(5));
        Flight expensive = TestFixtures.domestic("D4", 90, TestFixtures.NOW.plusDays(1));
        Flight tieA = TestFixtures.domestic("A1", 50, TestFixtures.NOW.plusDays(3));

        assertTrue(cheap.compareTo(expensive) < 0);
        assertTrue(expensive.compareTo(cheap) > 0);
        assertTrue(tieA.compareTo(cheap) < 0);      // same fare: "A1" before "D5"
        assertEquals(0, cheap.compareTo(cheap));
    }

    @Test
    void flightBuildsSeatsAndTracksAvailability() throws Exception {
        Flight flight = TestFixtures.domestic("D6", 80, TestFixtures.NOW.plusDays(1)); // 4 + 2 + 1 seats
        assertEquals(7, flight.getSeats().size());
        assertEquals(7, flight.getAvailableSeatCount());

        flight.findSeat("e2").reserve();            // lookup ignores case
        assertEquals(6, flight.getAvailableSeatCount());
        assertTrue(flight.hasAvailability());
        assertFalse(flight.getAvailableSeats().contains(flight.findSeat("E2")));
    }

    @Test
    void reservingTheSameSeatTwiceThrows() throws Exception {
        Flight flight = TestFixtures.domestic("D7", 80, TestFixtures.NOW.plusDays(1));
        Seat seat = flight.findSeat("B1");
        seat.reserve();
        assertThrows(SeatUnavailableException.class, seat::reserve);
        seat.release();
        seat.reserve();                              // free again after release
    }

    @Test
    void unknownSeatThrowsEntityNotFound() {
        Flight flight = TestFixtures.domestic("D8", 80, TestFixtures.NOW.plusDays(1));
        assertThrows(EntityNotFoundException.class, () -> flight.findSeat("Z99"));
    }

    @Test
    void constructorRejectsInvalidData() {
        assertThrows(IllegalArgumentException.class, () -> new DomesticFlight("X", TestFixtures.AIRLINE,
                "Cairo", "cairo", TestFixtures.NOW, 60, 50, 1, 0, 0));          // same origin/destination
        assertThrows(IllegalArgumentException.class, () -> new DomesticFlight("X", TestFixtures.AIRLINE,
                "Cairo", "Luxor", TestFixtures.NOW, 0, 50, 1, 0, 0));           // zero duration
        assertThrows(IllegalArgumentException.class, () -> new DomesticFlight("X", TestFixtures.AIRLINE,
                "Cairo", "Luxor", TestFixtures.NOW, 60, -5, 1, 0, 0));          // negative fare
        assertThrows(IllegalArgumentException.class, () -> new DomesticFlight("X", TestFixtures.AIRLINE,
                "Cairo", "Luxor", TestFixtures.NOW, 60, 50, 0, 0, 0));          // no seats
    }

    @Test
    void arrivalTimeIsDeparturePlusDuration() {
        Flight flight = TestFixtures.domestic("D9", 80, TestFixtures.NOW.plusDays(1));
        assertEquals(flight.getDepartureTime().plusMinutes(75), flight.getArrivalTime());
    }
}
