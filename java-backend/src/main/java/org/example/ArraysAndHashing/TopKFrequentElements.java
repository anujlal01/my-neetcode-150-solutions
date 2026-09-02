package org.example.ArraysAndHashing;

import java.util.*;

/*
Given an integer array nums and an integer k, return the k most frequent elements. You may return the answer in any order.
Example 1:

Input: nums = [1,1,1,2,2,3], k = 2
Output: [1,2]
Example 2:

Input: nums = [1], k = 1
Output: [1]
 */
public class        TopKFrequentElements {
    //option 1:
    // key   = word
    //value = count fo frquency
    //sort map by value descending → [1,2,3]
    //return first k elements
    //treep map sort by key so we weill user frequency as key  and value as list


    public int[] topKFrequentSortedMap(int[] nums, int k) {

        // step 1: count frequencies
        Map<Integer, Integer> freq = new HashMap<>();
        for (int n : nums)
            freq.merge(n, 1, Integer::sum);

        // step 2: flip → TreeMap<freq, list of nums>
        // list because two numbers can have the same frequency
        TreeMap<Integer, List<Integer>> sorted = new TreeMap<>();
        for (int num : freq.keySet()) {
            int f = freq.get(num);
            sorted.computeIfAbsent(f, x -> new ArrayList<>()).add(num);
        }

        // step 3: iterate descending, collect k elements
        int[] result = new int[k];
        int idx = 0;
        for (int f : sorted.descendingKeySet()) {
            for (int num : sorted.get(f)) {
                result[idx++] = num;
                if (idx == k) return result;
            }
        }

        return result;
    }

    //option2
    //Max Heap (O(n log k))
    //push all (freq, num) into a max heap
    //pop k times → top k elements
    public int[] topKFrequentHeap(int[] nums, int k) {

        // step 1: count frequencies
        Map<Integer, Integer> freq = new HashMap<>();
        for (int n : nums)
            freq.merge(n, 1, Integer::sum);

        // step 2: min heap ordered by frequency
        PriorityQueue<int[]> heap = new PriorityQueue<>(
                (a, b) -> a[1] - b[1]  // compare by frequency
        );

        for (int num : freq.keySet()) {
            heap.offer(new int[]{num, freq.get(num)});
            if (heap.size() > k)
                heap.poll();  // remove least frequent
        }

        // step 3: extract remaining k elements
        int[] result = new int[k];
        for (int i = 0; i < k; i++)
            result[i] = heap.poll()[0];

        return result;
    }

    /*
    Option 3 — Bucket Sort (O(n)) ← best
    Key insight:

    frequency can never be greater than n (length of array)

    So create n+1 buckets where index = frequency:
     bascialy List index is how may time word si repeated  and value is the word.

     */


    //option 3

    public int[] topKFrequent(int[] nums, int k) {

        // step 1: count frequencies in the map
        Map<Integer, Integer> freq = new HashMap<>();
        for (int n : nums)
            freq.merge(n, 1, Integer::sum);

        // step 2: bucket[i] = list of numbers that appear i times
        //index represent frequency
        List<Integer>[] bucket = new List[nums.length + 1];
        for (int num : freq.keySet()) {
            int f = freq.get(num);
            if (bucket[f] == null)
                bucket[f] = new ArrayList<>();
            bucket[f].add(num);
        }

        // step 3: read right to left, collect until we have k elements
        // step 3: read right to left, collect until we have k elements
        int[] result = new int[k];
        int idx = 0;
        for (int i = bucket.length - 1; i >= 0 && idx < k; i--) {
            if (bucket[i] == null) continue;
            for (int num : bucket[i]) {
                result[idx++] = num;
                if (idx == k) break;
            }
        }
        return result;
    }

    public static void main(String[] args) {
        TopKFrequentElements sol = new TopKFrequentElements();

        System.out.println(Arrays.toString(
                sol.topKFrequent(new int[]{1, 1, 1, 2, 2, 3}, 2)));  // [1, 2]

        System.out.println(Arrays.toString(
                sol.topKFrequent(new int[]{1}, 1)));             // [1]
    }
}
