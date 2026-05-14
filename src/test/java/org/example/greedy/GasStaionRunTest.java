package org.example.greedy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GasStaionRunTest {

    @Test
    void test_canCompleteCircuit_validStart() {
        assertEquals(3, GasStaionRun.canCompleteCircuit(new int[]{1,2,3,4,5}, new int[]{3,4,5,1,2}));
    }

    @Test
    void test_canCompleteCircuit_impossible() {
        assertEquals(-1, GasStaionRun.canCompleteCircuit(new int[]{2,3,4}, new int[]{3,4,3}));
    }

    @Test
    void test_canCompleteCircuit_singleStation() {
        assertEquals(0, GasStaionRun.canCompleteCircuit(new int[]{5}, new int[]{4}));
    }
}
