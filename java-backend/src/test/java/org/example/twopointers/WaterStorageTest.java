package org.example.twopointers;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WaterStorageTest {

    @Test
    void test_trap_typicalCase() {
        assertEquals(6, WaterStorage.trap(new int[]{0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1}));
    }

    @Test
    void test_trap_simpleCase() {
        assertEquals(9, WaterStorage.trap(new int[]{4, 2, 0, 3, 2, 5}));
    }

    @Test
    void test_trap_noWater() {
        assertEquals(0, WaterStorage.trap(new int[]{1, 2, 3}));
    }
}
