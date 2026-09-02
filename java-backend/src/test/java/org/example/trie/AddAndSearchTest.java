package org.example.trie;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AddAndSearchTest {

    @Test
    void test_search_exactMatch() {
        AddAndSearch dict = new AddAndSearch();
        dict.insert("bad");
        dict.insert("dad");
        dict.insert("mad");
        assertTrue(dict.search("bad"));
        assertFalse(dict.search("pad"));
    }

    @Test
    void test_search_wildcardDot() {
        AddAndSearch dict = new AddAndSearch();
        dict.insert("bad");
        dict.insert("dad");
        assertTrue(dict.search(".ad"));
        assertTrue(dict.search("b.."));
    }

    @Test
    void test_searchStack_wildcardDot() {
        AddAndSearch dict = new AddAndSearch();
        dict.insert("bad");
        dict.insert("mad");
        assertTrue(dict.searchStack(".ad"));
        assertFalse(dict.searchStack("x.."));
    }
}
