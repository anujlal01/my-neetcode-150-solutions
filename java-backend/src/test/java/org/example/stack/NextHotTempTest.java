package org.example.stack;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NextHotTempTest {

    @Test
    void test_dailyTemperatures_typicalCase() {
        NextHotTemp solution = new NextHotTemp();
        assertArrayEquals(new int[]{1, 1, 4, 2, 1, 1, 0, 0},
                solution.dailyTemperatures(new int[]{73, 74, 75, 71, 69, 72, 76, 73}));
    }

    @Test
    void test_dailyTemperatures_noWarmerDay() {
        NextHotTemp solution = new NextHotTemp();
        assertArrayEquals(new int[]{0, 0, 0},
                solution.dailyTemperatures(new int[]{100, 90, 80}));
    }

    @Test
    void test_dailyTemperatures_increasingTemps() {
        NextHotTemp solution = new NextHotTemp();
        assertArrayEquals(new int[]{1, 1, 0},
                solution.dailyTemperatures(new int[]{1, 2, 3}));
    }
}
