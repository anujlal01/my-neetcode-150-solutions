package org.example.dynamic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.List;

class wordbreakWithAllPartitionsTest {

    @Test
    void test_wordBreak_returnsAllSentences() {
        List<String> result = wordbreakWithAllPartitions.wordBreak("catsanddog",
            Arrays.asList("cat","cats","and","sand","dog"));
        assertFalse(result.isEmpty());
        assertTrue(result.contains("cats and dog") || result.contains("cat sand dog"));
    }

    @Test
    void test_wordBreak_noSolution() {
        List<String> result = wordbreakWithAllPartitions.wordBreak("catsandog",
            Arrays.asList("cats","dog","sand","and","cat"));
        assertTrue(result.isEmpty());
    }

    @Test
    void test_wordBreak_singleWord() {
        List<String> result = wordbreakWithAllPartitions.wordBreak("apple",
            Arrays.asList("apple"));
        assertEquals(1, result.size());
    }
}
