package org.example.miscDSA;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class KMPStringMatchingTest {

    @Test
    void test_strStr_found() {
        assertEquals(2, KMPStringMatching.strStr("hello", "ll"));
    }

    @Test
    void test_strStr_notFound() {
        assertEquals(-1, KMPStringMatching.strStr("aaaaa", "bba"));
    }

    @Test
    void test_strStr_emptyNeedle() {
        assertEquals(0, KMPStringMatching.strStr("hello", ""));
    }
}
