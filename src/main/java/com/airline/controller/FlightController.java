package com.airline.controller;

import com.airline.exception.AirlineException;
import com.airline.model.Airline;
import com.airline.model.CharterFlight;
import com.airline.model.DomesticFlight;
import com.airline.model.Flight;
import com.airline.model.InternationalFlight;
import com.airline.service.ReservationService;
import com.airline.util.GenericSorter;

import java.time.LocalDateTime;
import java.util.List;

/** Sits between the flight screens (GUI) and the model: searching, sorting and adding flights. */
public class FlightController {
    public static final String[] FLIGHT_TYPES = {"Domestic", "International", "Charter"};

    private final ReservationService service;

    public FlightController(ReservationService service) {
        this.service = service;
    }

    /** Searches upcoming flights and sorts them with our GenericSorter. */
    public List<Flight> getFlights(String origin, String destination, SortOption sortOption) {
        List<Flight> result = service.searchFlights(origin, destination);
        GenericSorter.sort(result, sortOption.getComparator());
        return result;
    }

    public List<Airline> getAirlines() {
        return service.getAirlines();
    }

    /** Creates the right Flight subclass for the chosen type (Domestic / International / Charter). */
    public Flight addFlight(String type, String flightNumber, String airlineCode, String origin,
                            String destination, LocalDateTime departure, int durationMinutes,
                            double baseFare) throws AirlineException {
        Airline airline = service.findAirline(airlineCode);
        Flight flight;
        switch (type) {
            case "Domestic":
                flight = new DomesticFlight(flightNumber, airline, origin, destination, departure,
                        durationMinutes, baseFare, 24, 6, 2);
                break;
            case "International":
                flight = new InternationalFlight(flightNumber, airline, origin, destination, departure,
                        durationMinutes, baseFare, 30, 10, 4);
                break;
            case "Charter":
                flight = new CharterFlight(flightNumber, airline, origin, destination, departure,
                        durationMinutes, baseFare, 40, 0, 0);
                break;
            default:
                throw new IllegalArgumentException("Unknown flight type: " + type);
        }
        service.addFlight(flight);
        return flight;
    }
}
