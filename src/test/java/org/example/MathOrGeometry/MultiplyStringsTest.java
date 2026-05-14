package org.example.MathOrGeometry;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MultiplyStringsTest {

    @Test
    void test_multiply_basicCase() {
        assertEquals("6", new MultiplyStrings().multiply("2", "3"));
    }

    @Test
    void test_multiply_largeNumbers() {
        assertEquals("56088", new MultiplyStrings().multiply("123", "456"));
    }

    @Test
    void test_multiply_byZero() {
        assertEquals("0", new MultiplyStrings().multiply("99", "0"));
    }
}
