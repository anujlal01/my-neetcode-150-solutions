package org.example.BitManipulation;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SumOfTwoIntegersTest {

    @Test
    void test_getSum_basicCase() {
        assertEquals(5, SumOfTwoIntegers.getSum(2, 3));
    }

    @Test
    void test_getSum_withZero() {
        assertEquals(7, SumOfTwoIntegers.getSum(7, 0));
    }

    @Test
    void test_getSum_negativeNumber() {
        assertEquals(1, SumOfTwoIntegers.getSum(3, -2));
    }
}
