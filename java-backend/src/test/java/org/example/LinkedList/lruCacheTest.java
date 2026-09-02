package org.example.LinkedList;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class lruCacheTest {

    @Test
    void test_lruCache_basicGetPut() {
        lruCache cache = new lruCache(2);
        cache.put(1, 1);
        cache.put(2, 2);
        assertEquals(1, cache.get(1));
        cache.put(3, 3); // evicts key 2
        assertEquals(-1, cache.get(2));
    }

    @Test
    void test_lruCache_getMissingKey() {
        lruCache cache = new lruCache(1);
        assertEquals(-1, cache.get(99));
    }

    @Test
    void test_lruCache_updateExistingKey() {
        lruCache cache = new lruCache(2);
        cache.put(1, 10);
        cache.put(1, 20);
        assertEquals(20, cache.get(1));
    }
}
