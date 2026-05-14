package org.example.dynamic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class decodeWaysTest {

    @Test
    void test_numDecodings_basicCase() {
        assertEquals(2, decodeways.numDecodings("12"));
    }

    @Test
    void test_numDecodings_multipleWays() {
        assertEquals(3, decodeways.numDecodings("226"));
    }

    @Test
    void test_numDecodings_startsWithZero() {
        assertEquals(0, decodeways.numDecodings("06"));
    }
}
