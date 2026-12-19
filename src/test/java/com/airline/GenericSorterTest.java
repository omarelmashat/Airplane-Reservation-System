package com.airline;

import com.airline.controller.SortOption;
import com.airline.model.Flight;
import com.airline.util.GenericSorter;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GenericSorterTest {

    @Test
    void sortsFlightsByNaturalOrderCheapestFirst() {
        Flight a = TestFixtures.domestic("D1", 90, TestFixtures.NOW.plusDays(3));
        Flight b = TestFixtures.domestic("D2", 40, TestFixtures.NOW.plusDays(1));
        Flight c = TestFixtures.international("I1", 250, TestFixtures.NOW.plusDays(2));
        List<Flight> flights = new ArrayList<>(Arrays.asList(c, a, b));

        GenericSorter.sort(flights);

        assertEquals(Arrays.asList(b, a, c), flights);
    }

    @Test
    void sortsFlightsWithEverySortOption() {
        Flight a = TestFixtures.domestic("D1", 90, TestFixtures.NOW.plusDays(3));        // Luxor, 75 min
        Flight b = TestFixtures.international("I1", 40, TestFixtures.NOW.plusDays(1));   // Dubai, 225 min
        Flight c = TestFixtures.domestic("D2", 60, TestFixtures.NOW.plusDays(2));        // Luxor, 75 min

        List<Flight> byDeparture = new ArrayList<>(Arrays.asList(a, b, c));
        GenericSorter.sort(byDeparture, SortOption.DEPARTURE.getComparator());
        assertEquals(Arrays.asList(b, c, a), byDeparture);

        List<Flight> byDuration = new ArrayList<>(Arrays.asList(b, a, c));
        GenericSorter.sort(byDuration, SortOption.DURATION.getComparator());
        assertEquals(Arrays.asList(a, c, b), byDuration);      // a and c tie (75 min): stable, keeps a before c

        List<Flight> byDestination = new ArrayList<>(Arrays.asList(a, b, c));
        GenericSorter.sort(byDestination, SortOption.DESTINATION.getComparator());
        assertEquals("Dubai", byDestination.get(0).getDestination());

        List<Flight> byPrice = new ArrayList<>(Arrays.asList(a, b, c));
        GenericSorter.sort(byPrice, SortOption.PRICE.getComparator());
        assertEquals(Arrays.asList(b, c, a), byPrice);
    }

    @Test
    void worksForAnyTypeNotJustFlights() {
        List<Integer> numbers = new ArrayList<>(Arrays.asList(5, 3, 9, 1, 3));
        GenericSorter.sort(numbers);
        assertEquals(Arrays.asList(1, 3, 3, 5, 9), numbers);

        List<String> words = new ArrayList<>(Arrays.asList("pear", "fig", "banana"));
        GenericSorter.sort(words, Comparator.comparingInt(String::length));
        assertEquals(Arrays.asList("fig", "pear", "banana"), words);
    }

    @Test
    void arrayVersionSortsInPlace() {
        String[] cities = {"Luxor", "Aswan", "Dubai", "Cairo"};
        GenericSorter.sort(cities);
        assertEquals("Aswan", cities[0]);
        assertEquals("Luxor", cities[3]);
    }

    @Test
    void handlesEmptySingleAndAlreadySortedLists() {
        List<Integer> empty = new ArrayList<>();
        GenericSorter.sort(empty);
        assertEquals(0, empty.size());

        List<Integer> single = new ArrayList<>(Collections.singletonList(7));
        GenericSorter.sort(single);
        assertEquals(Collections.singletonList(7), single);

        List<Integer> sorted = new ArrayList<>(Arrays.asList(1, 2, 3));
        GenericSorter.sort(sorted);
        assertEquals(Arrays.asList(1, 2, 3), sorted);
    }

    @Test
    void matchesTheJavaLibrarySortOnRandomData() {
        Random random = new Random(42);
        for (int round = 0; round < 50; round++) {
            List<Integer> mine = new ArrayList<>();
            for (int i = 0; i < random.nextInt(60); i++) {
                mine.add(random.nextInt(100));
            }
            List<Integer> expected = new ArrayList<>(mine);
            Collections.sort(expected);
            GenericSorter.sort(mine);
            assertEquals(expected, mine);
        }
    }

    @Test
    void sortedCopyLeavesTheSourceUntouched() {
        List<Integer> source = Arrays.asList(3, 1, 2);
        List<Integer> copy = GenericSorter.sortedCopy(source, Comparator.<Integer>naturalOrder());
        assertEquals(Arrays.asList(1, 2, 3), copy);
        assertEquals(Arrays.asList(3, 1, 2), source);
    }

    @Test
    void rejectsNullArguments() {
        assertThrows(IllegalArgumentException.class,
                () -> GenericSorter.sort(null, Comparator.<Integer>naturalOrder()));
        assertThrows(IllegalArgumentException.class,
                () -> GenericSorter.sort(new ArrayList<Integer>(), null));
    }
}
