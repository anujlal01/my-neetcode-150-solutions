package org.example.dynamic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class maxProfitStocksTest {

    @Test
    void test_maxProfit_basicCase() {
        assertEquals(5, maxProfitStocks.maxProfit(new int[]{7,1,5,3,6,4}));
    }

    @Test
    void test_maxProfit_noProfit() {
        assertEquals(0, maxProfitStocks.maxProfit(new int[]{7,6,4,3,1}));
    }

    @Test
    void test_maxProfit_singleDay() {
        assertEquals(0, maxProfitStocks.maxProfit(new int[]{5}));
    }
}
