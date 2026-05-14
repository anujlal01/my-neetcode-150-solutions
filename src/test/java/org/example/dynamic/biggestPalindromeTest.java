package org.example.dynamic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class biggestPalindromeTest {

    @Test
    void test_longestPalindrome_basicCase() {
        assertEquals("bab", biggestPalindrome.longestPalindrome("babad"));
    }

    @Test
    void test_countSubstrings_basicCase() {
        assertEquals(3, new biggestPalindrome().countSubstrings("abc"));
    }

    @Test
    void test_longestPalindrome_singleChar() {
        assertEquals("a", biggestPalindrome.longestPalindrome("a"));
    }
}
