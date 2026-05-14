package org.example.dynamic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class longestCommonSubsequenceDPTest {

    @Test
    void test_lcs_basicCase() {
        assertEquals(3, longestCommonSubsequenceDP.lcs("abcde", "ace"));
    }

    @Test
    void test_lcs_noCommon() {
        assertEquals(0, longestCommonSubsequenceDP.lcs("abc", "def"));
    }

    @Test
    void test_lcs_identical() {
        assertEquals(3, longestCommonSubsequenceDP.lcs("abc", "abc"));
    }
}
