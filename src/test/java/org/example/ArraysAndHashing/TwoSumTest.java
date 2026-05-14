package org.example.ArraysAndHashing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TwoSumTest {

    @Test
    void test_getTwoSum_basicCase() {
        TwoSum solution = new TwoSum();
        assertArrayEquals(new int[]{0, 1}, solution.getTwoSum(new int[]{2, 7, 11, 15}, 9));
    }

    @Test
    void test_getTwoSum_targetAtEnd() {
        TwoSum solution = new TwoSum();
        assertArrayEquals(new int[]{1, 2}, solution.getTwoSum(new int[]{3, 2, 4}, 6));
    }

    @Test
    void test_getTwoSum_duplicateValues() {
        TwoSum solution = new TwoSum();
        assertArrayEquals(new int[]{0, 1}, solution.getTwoSum(new int[]{3, 3}, 6));
    }
}
