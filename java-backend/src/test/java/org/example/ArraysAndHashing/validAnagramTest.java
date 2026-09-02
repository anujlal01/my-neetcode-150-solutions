package org.example.ArraysAndHashing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class validAnagramTest {

    @Test
    void test_isAnagram_validAnagram() {
        validAnagram solution = new validAnagram();
        assertTrue(solution.isAnagram("anagram", "nagaram"));
    }

    @Test
    void test_isAnagram_notAnagram() {
        validAnagram solution = new validAnagram();
        assertFalse(solution.isAnagram("rat", "car"));
    }

    @Test
    void test_isAnagram_differentLengths() {
        validAnagram solution = new validAnagram();
        assertFalse(solution.isAnagram("a", "ab"));
    }
}
