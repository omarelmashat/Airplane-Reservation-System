package com.airline.controller;

import com.airline.model.Flight;

import java.util.Comparator;

/**
 * The orderings a user can choose for the flight list. Each option carries a Comparator, so adding a new
 * ordering = adding one line here (nothing else changes: GenericSorter works with any Comparator).
 */
public enum SortOption {
    PRICE("Price: low to high", Comparator.<Flight>naturalOrder()),
    DEPARTURE("Departure time: earliest first", Comparator.comparing(Flight::getDepartureTime)),
    DURATION("Duration: shortest first", Comparator.comparingInt(Flight::getDurationMinutes)),
    DESTINATION("Destination: A to Z", Comparator.comparing(Flight::getDestination, String.CASE_INSENSITIVE_ORDER));

    private final String label;
    private final Comparator<Flight> comparator;

    SortOption(String label, Comparator<Flight> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    public Comparator<Flight> getComparator() {
        return comparator;
    }

    @Override
    public String toString() {
        return label;
    }
}
