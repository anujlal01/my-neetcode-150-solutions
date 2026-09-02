package org.example.BinarySearch;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TimeBaseKVStoreTest {

    @Test
    void test_timeMap_setAndGet() {
        TimeBaseKVStore outer = new TimeBaseKVStore();
        TimeBaseKVStore.TimeMap timeMap = outer.new TimeMap();
        timeMap.set("foo", "bar", 1);
        assertEquals("bar", timeMap.get("foo", 1));
        assertEquals("bar", timeMap.get("foo", 3));
    }

    @Test
    void test_timeMap_getBeforeSet() {
        TimeBaseKVStore outer = new TimeBaseKVStore();
        TimeBaseKVStore.TimeMap timeMap = outer.new TimeMap();
        timeMap.set("foo", "bar", 2);
        assertEquals("", timeMap.get("foo", 1));
    }

    @Test
    void test_timeMap_multipleValues() {
        TimeBaseKVStore outer = new TimeBaseKVStore();
        TimeBaseKVStore.TimeMap timeMap = outer.new TimeMap();
        timeMap.set("foo", "bar", 1);
        timeMap.set("foo", "bar2", 4);
        assertEquals("bar", timeMap.get("foo", 3));
        assertEquals("bar2", timeMap.get("foo", 4));
    }
}
