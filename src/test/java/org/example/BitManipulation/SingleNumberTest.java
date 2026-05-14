package org.example.BitManipulation;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SingleNumberTest {

    @Test
    void test_singleNumber_basicCase() {
        assertEquals(1, SingleNumber.singleNumber(new int[]{2,2,1}));
    }

    @Test
    void test_singleNumber_singleElement() {
        assertEquals(5, SingleNumber.singleNumber(new int[]{5}));
    }

    @Test
    void test_singleNumber_multipleDistractors() {
        assertEquals(4, SingleNumber.singleNumber(new int[]{4,1,2,1,2}));
    }
}
