package com.airline.model;

/** Interface: anything that has a limited number of places that can be reserved (e.g. a Flight). */
public interface Reservable {
    int getAvailableSeatCount();

    default boolean hasAvailability() {
        return getAvailableSeatCount() > 0;
    }
}
