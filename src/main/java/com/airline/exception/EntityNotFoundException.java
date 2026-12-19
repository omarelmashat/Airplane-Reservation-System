package com.airline.exception;

/** Thrown when a flight, seat, passenger or booking cannot be found. */
public class EntityNotFoundException extends AirlineException {
    public EntityNotFoundException(String entityType, String id) {
        super(entityType + " '" + id + "' was not found.");
    }
}
