package com.airline.model;

/**
 * Abstract superclass for people in the system. Fields are private; setters validate (encapsulation).
 * Subclasses define their own role and discount (polymorphism).
 */
public abstract class Person {
    private final String id;
    private String name;
    private String email;

    protected Person(String id, String name, String email) {
        this.id = id;
        setName(name);
        setEmail(email);
    }

    public abstract String getRole();

    /** Fraction between 0 and 1 taken off every fare. */
    public abstract double getDiscountRate();

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public final void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be empty");
        }
        this.name = name.trim();
    }

    public String getEmail() {
        return email;
    }

    public final void setEmail(String email) {
        if (email == null || !email.contains("@") || email.startsWith("@") || email.endsWith("@")) {
            throw new IllegalArgumentException("Email address is not valid");
        }
        this.email = email.trim().toLowerCase();
    }

    @Override
    public String toString() {
        return name + " (" + getRole() + ")";
    }
}
