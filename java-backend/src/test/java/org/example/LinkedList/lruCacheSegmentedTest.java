package org.example.LinkedList;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class lruCacheSegmentedTest {

    @Test
    void test_segmentedCache_basicGetPut() {
        lruCacheSegmented outer = new lruCacheSegmented();
        lruCacheSegmented.SegmentedLRUCache cache = outer.new SegmentedLRUCache(4, 2);
        cache.put(1, 10);
        cache.put(2, 20);
        assertEquals(10, cache.get(1));
        assertEquals(20, cache.get(2));
    }

    @Test
    void test_segmentedCache_missingKey() {
        lruCacheSegmented outer = new lruCacheSegmented();
        lruCacheSegmented.SegmentedLRUCache cache = outer.new SegmentedLRUCache(4, 2);
        assertEquals(-1, cache.get(99));
    }

    @Test
    void test_segmentedCache_updateValue() {
        lruCacheSegmented outer = new lruCacheSegmented();
        lruCacheSegmented.SegmentedLRUCache cache = outer.new SegmentedLRUCache(4, 2);
        cache.put(5, 100);
        cache.put(5, 200);
        assertEquals(200, cache.get(5));
    }
}
