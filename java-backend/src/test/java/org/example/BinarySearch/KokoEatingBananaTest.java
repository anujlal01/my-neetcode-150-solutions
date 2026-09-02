package org.example.BinarySearch;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class KokoEatingBananaTest {

    @Test
    void test_minEatingSpeed_basicCase() {
        KokoEatingBanana solution = new KokoEatingBanana();
        assertEquals(4, solution.minEatingSpeed(new int[]{3, 6, 7, 11}, 8));
    }

    @Test
    void test_minEatingSpeed_tightHours() {
        KokoEatingBanana solution = new KokoEatingBanana();
        assertEquals(30, solution.minEatingSpeed(new int[]{30, 11, 23, 4, 20}, 5));
    }

    @Test
    void test_minEatingSpeed_singlePile() {
        KokoEatingBanana solution = new KokoEatingBanana();
        assertEquals(3, solution.minEatingSpeed(new int[]{3}, 1));
    }
}
