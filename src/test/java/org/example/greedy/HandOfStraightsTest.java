package org.example.greedy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HandOfStraightsTest {

    @Test
    void test_isNStraightHand_validGroups() {
        assertTrue(HandOfStraights.isNStraightHand(new int[]{1,2,3,6,2,3,4,7,8}, 3));
    }

    @Test
    void test_isNStraightHand_notDivisible() {
        assertFalse(HandOfStraights.isNStraightHand(new int[]{1,2,3,4,5}, 4));
    }

    @Test
    void test_isNStraightHand_gapInSequence() {
        assertFalse(HandOfStraights.isNStraightHand(new int[]{1,3,4,5,6}, 3));
    }
}
