package org.example.trie;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TrieTest {

    @Test
    void test_insertAndStartsWith_found() {
        Trie trie = new Trie();
        trie.insert("apple");
        assertTrue(trie.startsWith("app"));
        assertTrue(trie.startsWith("apple"));
    }

    @Test
    void test_startsWith_notFound() {
        Trie trie = new Trie();
        trie.insert("apple");
        assertFalse(trie.startsWith("apl"));
    }

    @Test
    void test_traverse_returnsEndNode() {
        Trie trie = new Trie();
        trie.insert("cat");
        assertNotNull(trie.traverse("cat"));
        assertNull(trie.traverse("dog"));
    }
}
