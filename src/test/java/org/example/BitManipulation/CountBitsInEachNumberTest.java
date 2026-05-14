package org.example.BitManipulation;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CountBitsInEachNumberTest {

    @Test
    void test_countBits_basicCase() {
        assertArrayEquals(new int[]{0,1,1}, CountBitsInEachNumber.countBits(2));
    }

    @Test
    void test_countBits_zeroInput() {
        assertArrayEquals(new int[]{0}, CountBitsInEachNumber.countBits(0));
    }

    @Test
    void test_countBits_five() {
        assertArrayEquals(new int[]{0,1,1,2,1,2}, CountBitsInEachNumber.countBits(5));
    }
}
