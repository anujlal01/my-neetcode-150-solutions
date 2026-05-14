package org.example.dynamic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class longestCommonSubsequencePathDFSTest {

    @Test
    void test_lcsCountAndSequence_basicCase() {
        int[] result = longestCommonSubsequencePathDFS.lcsCountAndSequence("abcde", "ace");
        assertEquals(3, result[0]);
    }

    @Test
    void test_lcsCountAndSequence_noCommon() {
        int[] result = longestCommonSubsequencePathDFS.lcsCountAndSequence("abc", "def");
        assertEquals(0, result[0]);
    }

    @Test
    void test_lcsCountAndSequence_identical() {
        int[] result = longestCommonSubsequencePathDFS.lcsCountAndSequence("abc", "abc");
        assertEquals(3, result[0]);
    }
}
