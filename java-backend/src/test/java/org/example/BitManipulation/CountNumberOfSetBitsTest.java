package org.example.BitManipulation;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CountNumberOfSetBitsTest {

    @Test
    void test_hammingWeight_basicCase() {
        assertEquals(3, CountNumberOfSetBits.hammingWeight(11));
    }

    @Test
    void test_hammingWeight_allZeros() {
        assertEquals(0, CountNumberOfSetBits.hammingWeight(0));
    }

    @Test
    void test_hammingWeight_powerOfTwo() {
        assertEquals(1, CountNumberOfSetBits.hammingWeight(16));
    }
}
