package org.example.dynamic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CoinChange2Test {

    @Test
    void test_change_basicCase() {
        assertEquals(4, CoinChange2.change(5, new int[]{1,2,5}));
    }

    @Test
    void test_change_impossible() {
        assertEquals(0, CoinChange2.change(3, new int[]{2}));
    }

    @Test
    void test_change_zeroAmount() {
        assertEquals(1, CoinChange2.change(0, new int[]{1,2,5}));
    }
}
