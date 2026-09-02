package org.example.dynamic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MaxIncreasingSubSeqTest {

    @Test
    void test_lengthOfLIS_basicCase() {
        assertEquals(4, MaxIncreasingSubSeq.calculateSubSeq(new int[]{10,9,2,5,3,7,101,18}));
    }

    @Test
    void test_lengthOfLIS_mixedCase() {
        assertEquals(4, MaxIncreasingSubSeq.calculateSubSeq(new int[]{0,1,0,3,2,3}));
    }

    @Test
    void test_lengthOfLIS_singleElement() {
        assertEquals(1, MaxIncreasingSubSeq.calculateSubSeq(new int[]{5}));
    }
}
