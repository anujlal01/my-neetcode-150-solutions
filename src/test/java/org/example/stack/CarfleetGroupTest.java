package org.example.stack;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CarfleetGroupTest {

    @Test
    void test_carFleet_typicalCase() {
        CarfleetGroup solution = new CarfleetGroup();
        assertEquals(3, solution.carFleet(12, new int[]{10, 8, 0, 5, 3}, new int[]{2, 4, 1, 1, 3}));
    }

    @Test
    void test_carFleet_singleCar() {
        CarfleetGroup solution = new CarfleetGroup();
        assertEquals(1, solution.carFleet(10, new int[]{0}, new int[]{1}));
    }

    @Test
    void test_carFleet_twoFleets() {
        CarfleetGroup solution = new CarfleetGroup();
        // pos=4 arrives in 6, pos=2 arrives in 8 → separate; pos=0 arrives in 5 → joins pos=2
        assertEquals(2, solution.carFleet(10, new int[]{0, 2, 4}, new int[]{2, 1, 1}));
    }
}
