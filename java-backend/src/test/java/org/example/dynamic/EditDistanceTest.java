package org.example.dynamic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EditDistanceTest {

    @Test
    void test_minDistance_basicCase() {
        assertEquals(3, new EditDistance().minDistance("horse", "ros"));
    }

    @Test
    void test_minDistance_emptyWord() {
        assertEquals(3, new EditDistance().minDistance("abc", ""));
    }

    @Test
    void test_minDistance_sameWord() {
        assertEquals(0, new EditDistance().minDistance("abc", "abc"));
    }
}
