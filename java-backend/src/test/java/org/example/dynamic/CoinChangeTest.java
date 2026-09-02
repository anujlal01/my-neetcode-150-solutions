package org.example.dynamic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CoinChangeTest {

    @Test
    void test_coinChange_basicCase() {
        assertEquals(2, CoinChange.coinChange(new int[]{1,5,10}, 11));
    }

    @Test
    void test_coinChange_impossible() {
        assertEquals(-1, CoinChange.coinChange(new int[]{2}, 3));
    }

    @Test
    void test_coinChange_exactMatch() {
        assertEquals(1, CoinChange.coinChange(new int[]{5}, 5));
    }
}
