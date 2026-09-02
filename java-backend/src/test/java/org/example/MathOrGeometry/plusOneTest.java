package org.example.MathOrGeometry;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class plusOneTest {

    @Test
    void test_addPlusOne_basicCase() {
        assertArrayEquals(new int[]{1,2,4}, plusOne.AddPlusOne(new int[]{1,2,3}));
    }

    @Test
    void test_addPlusOne_carryOver() {
        assertArrayEquals(new int[]{1,0,0,0}, plusOne.AddPlusOne(new int[]{9,9,9}));
    }

    @Test
    void test_addPlusOne_singleDigit() {
        assertArrayEquals(new int[]{1}, plusOne.AddPlusOne(new int[]{0}));
    }
}
