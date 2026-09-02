package org.example.graphs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.List;

class WordLadderTest {

    @Test
    void test_ladderLength_basicCase() {
        List<String> wordList = Arrays.asList("hot","dot","dog","lot","log","cog");
        assertEquals(5, WordLadder.ladderLength("hit", "cog", wordList));
    }

    @Test
    void test_ladderLength_noPath() {
        List<String> wordList = Arrays.asList("hot","dot","dog","lot","log");
        assertEquals(0, WordLadder.ladderLength("hit", "cog", wordList));
    }

    @Test
    void test_ladderLength_directNeighbor() {
        List<String> wordList = Arrays.asList("hot");
        assertEquals(2, WordLadder.ladderLength("hit", "hot", wordList));
    }
}
