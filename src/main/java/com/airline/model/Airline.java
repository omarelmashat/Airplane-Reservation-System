package com.airline.model;

/** An airline operating flights. Flight HAS-A Airline (aggregation). */
public class Airline {
    private final String code;
    private final String name;

    public Airline(String code, String name) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Airline code must not be empty");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Airline name must not be empty");
        }
        this.code = code.trim().toUpperCase();
        this.name = name.trim();
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name + " (" + code + ")";
    }
}
