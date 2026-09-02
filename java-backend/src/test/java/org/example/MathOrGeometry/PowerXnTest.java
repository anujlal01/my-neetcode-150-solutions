package org.example.MathOrGeometry;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PowerXnTest {

    @Test
    void test_myPow_basicCase() {
        assertEquals(8.0, PowerXn.myPow(2.0, 3), 1e-9);
    }

    @Test
    void test_myPow_negativeExponent() {
        assertEquals(0.125, PowerXn.myPow(2.0, -3), 1e-9);
    }

    @Test
    void test_myPow_zeroExponent() {
        assertEquals(1.0, PowerXn.myPow(5.0, 0), 1e-9);
    }
}
