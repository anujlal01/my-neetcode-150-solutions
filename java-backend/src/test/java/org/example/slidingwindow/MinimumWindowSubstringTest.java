package org.example.slidingwindow;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MinimumWindowSubstringTest {

    @Test
    void test_minWindow_typicalCase() {
        MinimumWindowSubstring solution = new MinimumWindowSubstring();
        assertEquals("BANC", solution.minWindow("ADOBECODEBANC", "ABC"));
    }

    @Test
    void test_minWindow_exactMatch() {
        MinimumWindowSubstring solution = new MinimumWindowSubstring();
        assertEquals("a", solution.minWindow("a", "a"));
    }

    @Test
    void test_minWindow_noMatch() {
        MinimumWindowSubstring solution = new MinimumWindowSubstring();
        assertEquals("", solution.minWindow("a", "b"));
    }
}
