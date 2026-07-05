package org.example.BinarySearch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Design a time-based key-value data structure that can store multiple values for the
 * same key at different time
 * stamps and retrieve the key's value at a certain timestamp.
 *
 * Implement the TimeMap class:
 *
 * TimeMap() Initializes the object of the data structure.
 * void set(String key, String value, int timestamp) Stores the key key with the value value at the given time timestamp.
 * String get(String key, int timestamp) Returns a value such that set was called previously, with timestamp_prev <= timestamp. If there are multiple such values, it returns the value associated with the largest timestamp_prev. If there are no values, it returns "".
 * Example 1:
 *
 */
public class TimeBaseKVStore {

   /* Map<String, List<(timestamp, value)>>

    So each key maps to a time-ordered list of entries.

    Example:

            "foo" → [(1,"bar"), (4,"bar2")]

            For each key, store values in sorted order of timestamps, then
            binary search to find the latest valid one.

set(key, value, timestamp)
Just append:
map[key].add((timestamp, value))
Time: O(1)

2. get(key, timestamp)

We want:

largest timestamp_prev ≤ timestamp
This is:
👉 binary search on timestamps
🔍 Binary Search Logic
We search for the rightmost valid timestamp ≤ target
Steps:
Let list be:
[(t1,v1), (t2,v2), ..., (tn,vn)]
We binary search on t.
Condition:
if t <= target → candidate, move right
else → move left


    */

    class TimeMap {

        private Map<String, List<Pair>> map;

        private class Pair {
            int timestamp;
            String value;

            Pair(int timestamp, String value) {
                this.timestamp = timestamp;
                this.value = value;
            }
        }

        public TimeMap() {
            map = new HashMap<>();
        }

        public void set(String key, String value, int timestamp) {
            map.putIfAbsent(key, new ArrayList<>());
            map.get(key).add(new Pair(timestamp, value));
        }

        public String get(String key, int timestamp) {
            if (!map.containsKey(key)) return "";

            List<Pair> list = map.get(key);

            int low = 0, high = list.size() - 1;
            String result = "";

            while (low <= high) {
                int mid = low + (high - low) / 2;
                Pair p = list.get(mid);

                if (p.timestamp <= timestamp) {
                    result = p.value;      // valid candidate
                    low = mid + 1;         // try to find a later one
                } else {
                    high = mid - 1;
                }
            }

            return result;
        }
    }
}
