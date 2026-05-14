package org.example.slidingwindow;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class longestsubstringTest {

    @Test
    void test_lengthOfLongestSubstring_mixedRepeat() {
        assertEquals(3, longestsubstring.lengthOfLongestSubstring("abcabcbb"));
    }

    @Test
    void test_lengthOfLongestSubstring_allSame() {
        assertEquals(1, longestsubstring.lengthOfLongestSubstring("bbbbb"));
    }

    @Test
    void test_lengthOfLongestSubstring_emptyString() {
        assertEquals(0, longestsubstring.lengthOfLongestSubstring(""));
    }
}
