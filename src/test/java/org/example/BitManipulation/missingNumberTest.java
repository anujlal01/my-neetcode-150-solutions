package org.example.BitManipulation;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class missingNumberTest {

    @Test
    void test_missingNumber_basicCase() {
        assertEquals(2, missingNumber.missingNumber(new int[]{3,0,1}));
    }

    @Test
    void test_missingNumber_missingLast() {
        assertEquals(3, missingNumber.missingNumber(new int[]{0,1,2}));
    }

    @Test
    void test_missingNumber_singleElement() {
        assertEquals(1, missingNumber.missingNumber(new int[]{0}));
    }
}
