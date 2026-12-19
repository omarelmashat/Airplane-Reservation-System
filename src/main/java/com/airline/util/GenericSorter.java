package com.airline.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/**
 * Our own generic sort (insertion sort), used to order the bold entity of the project: Flights.
 * <p>
 * One algorithm, written once, works for ANY element type:
 * - {@link #sort(List)}            uses the element's natural order (Comparable, e.g. Flight by price)
 * - {@link #sort(List, Comparator)} uses any ordering passed in (departure, duration, destination ...)
 * - {@link #sort(Comparable[])}     textbook-style array version
 * Insertion sort is stable, so equal elements keep their original relative order.
 */
public final class GenericSorter {

    private GenericSorter() {
    }

    /** Sorts the list by the natural ordering of its elements. */
    public static <E extends Comparable<? super E>> void sort(List<E> list) {
        sort(list, Comparator.<E>naturalOrder());
    }

    /** Sorts the list in place using the given comparator. */
    public static <E> void sort(List<E> list, Comparator<? super E> comparator) {
        if (list == null || comparator == null) {
            throw new IllegalArgumentException("list and comparator must not be null");
        }
        for (int i = 1; i < list.size(); i++) {
            E current = list.get(i);
            int j = i - 1;
            while (j >= 0 && comparator.compare(list.get(j), current) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, current);
        }
    }

    /** Sorts an array by natural ordering (same algorithm, array form). */
    public static <E extends Comparable<? super E>> void sort(E[] array) {
        if (array == null) {
            throw new IllegalArgumentException("array must not be null");
        }
        for (int i = 1; i < array.length; i++) {
            E current = array[i];
            int j = i - 1;
            while (j >= 0 && array[j].compareTo(current) > 0) {
                array[j + 1] = array[j];
                j--;
            }
            array[j + 1] = current;
        }
    }

    /** Returns a new sorted list and leaves the source collection untouched. */
    public static <E> List<E> sortedCopy(Collection<? extends E> source, Comparator<? super E> comparator) {
        List<E> copy = new ArrayList<>(source);
        sort(copy, comparator);
        return copy;
    }
}
