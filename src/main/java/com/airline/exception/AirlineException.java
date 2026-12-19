package com.airline.exception;

/**
 * Base class of every business-rule error in the system (checked exception).
 * Catching AirlineException in the GUI handles all of the specific cases below.
 */
public class AirlineException extends Exception {
    public AirlineException(String message) {
        super(message);
    }

    public AirlineException(String message, Throwable cause) {
        super(message, cause);
    }
}
