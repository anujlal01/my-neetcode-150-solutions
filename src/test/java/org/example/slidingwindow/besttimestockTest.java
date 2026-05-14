package org.example.slidingwindow;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class besttimestockTest {

    @Test
    void test_maxProfit_typicalCase() {
        assertEquals(5, besttimestock.maxProfit(new int[]{7, 1, 5, 3, 6, 4}));
    }

    @Test
    void test_maxProfit_noProfitPossible() {
        assertEquals(0, besttimestock.maxProfit(new int[]{7, 6, 4, 3, 1}));
    }

    @Test
    void test_maxProfit_singleDay() {
        assertEquals(0, besttimestock.maxProfit(new int[]{5}));
    }
}
