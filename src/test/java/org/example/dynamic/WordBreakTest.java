package org.example.dynamic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.List;

class WordBreakTest {

    @Test
    void test_wordBreak_valid() {
        assertTrue(WordBreak.wordBreak("leetcode", Arrays.asList("leet","code")));
    }

    @Test
    void test_wordBreak_invalid() {
        assertFalse(WordBreak.wordBreak("catsandog", Arrays.asList("cats","dog","sand","and","cat")));
    }

    @Test
    void test_wordBreak_singleWord() {
        assertTrue(WordBreak.wordBreak("apple", Arrays.asList("apple")));
    }
}
