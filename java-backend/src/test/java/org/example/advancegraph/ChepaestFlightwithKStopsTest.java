package org.example.advancegraph;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ChepaestFlightwithKStopsTest {

    @Test
    void test_findCheapestPrice_basicCase() {
        int[][] flights = {{0,1,100},{1,2,100},{0,2,500}};
        assertEquals(200, ChepaestFlightwithKStops.findCheapestPrice(3, flights, 0, 2, 1));
    }

    @Test
    void test_findCheapestPrice_noPath() {
        int[][] flights = {{0,1,100},{1,2,100}};
        assertEquals(-1, ChepaestFlightwithKStops.findCheapestPrice(3, flights, 0, 2, 0));
    }

    @Test
    void test_findCheapestPrice_directFlight() {
        int[][] flights = {{0,1,100},{0,2,500}};
        assertEquals(500, ChepaestFlightwithKStops.findCheapestPrice(3, flights, 0, 2, 0));
    }
}
