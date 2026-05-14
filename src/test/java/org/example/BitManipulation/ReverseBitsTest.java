package org.example.BitManipulation;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReverseBitsTest {

    @Test
    void test_reverseBits_basicCase() {
        assertEquals(964176192, ReverseBits.reverseBits(43261596));
    }

    @Test
    void test_reverseBits_zero() {
        assertEquals(0, ReverseBits.reverseBits(0));
    }

    @Test
    void test_reverseBits_allOnes() {
        assertEquals(-1, ReverseBits.reverseBits(-1));
    }
}
