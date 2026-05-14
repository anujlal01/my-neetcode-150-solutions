package org.example.slidingwindow;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LongestRepeatingSubstringTest {

    @Test
    void test_characterReplacement_basicCase() {
        LongestRepeatingSubstring solution = new LongestRepeatingSubstring();
        assertEquals(4, solution.characterReplacement("ABAB", 2));
    }

    @Test
    void test_characterReplacement_oneReplacement() {
        LongestRepeatingSubstring solution = new LongestRepeatingSubstring();
        assertEquals(4, solution.characterReplacement("AABABBA", 1));
    }

    @Test
    void test_characterReplacement_zeroReplacements() {
        LongestRepeatingSubstring solution = new LongestRepeatingSubstring();
        assertEquals(2, solution.characterReplacement("AABB", 0));
    }
}
