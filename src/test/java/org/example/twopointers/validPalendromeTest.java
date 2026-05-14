package org.example.twopointers;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class validPalendromeTest {

    @Test
    void test_isPalindrome_validWithSpecialChars() {
        validPalendrome solution = new validPalendrome();
        assertTrue(solution.isPalindrome("A man, a plan, a canal: Panama"));
    }

    @Test
    void test_isPalindrome_notPalindrome() {
        validPalendrome solution = new validPalendrome();
        assertFalse(solution.isPalindrome("race a car"));
    }

    @Test
    void test_isPalindrome_emptyString() {
        validPalendrome solution = new validPalendrome();
        assertTrue(solution.isPalindrome(" "));
    }
}
