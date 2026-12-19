package com.airline.util;

import java.util.HashMap;
import java.util.Map;

/** Produces readable sequential ids such as P1001, BK2001, PAY3001. */
public final class IdGenerator {
    private static final Map<String, Integer> COUNTERS = new HashMap<>();

    private IdGenerator() {
    }

    public static synchronized String next(String prefix) {
        int value = COUNTERS.merge(prefix, 1, Integer::sum);
        return prefix + (1000 + value);
    }
}
