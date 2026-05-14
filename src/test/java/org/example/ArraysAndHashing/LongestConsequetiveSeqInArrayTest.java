package org.example.ArraysAndHashing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LongestConsequetiveSeqInArrayTest {

    @Test
    void test_longestConsecutive_typicalCase() {
        assertEquals(4, LongestConsequetiveSeqInArray.longestConsecutive(
                new int[]{100, 4, 200, 1, 3, 2}));
    }

    @Test
    void test_longestConsecutive_withDuplicates() {
        assertEquals(9, LongestConsequetiveSeqInArray.longestConsecutive(
                new int[]{0, 3, 7, 2, 5, 8, 4, 6, 0, 1}));
    }

    @Test
    void test_longestConsecutive_singleElement() {
        assertEquals(1, LongestConsequetiveSeqInArray.longestConsecutive(new int[]{5}));
    }
}
