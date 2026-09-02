package org.example.backtracking;

import java.util.ArrayList;
import java.util.List;
/*
LeetCode #46 — Permutations.
The Problem
Given an array of distinct integers, return all possible permutations.
Input:  [1, 2, 3]
Output: [[1,2,3], [1,3,2], [2,1,3], [2,3,1], [3,1,2], [3,2,1]]
Total permutations = N! → 3! = 6 ✓

 */
public class permutation {

    public static void  main(String[] args) {
        int[] num = { 1,2,3 };
        /**
         * At each step:
         * → pick any number that is NOT already used
         * → add it to current path
         * → continue building
         * → when path size == n → we found a permutation
         * → backtrack (undo)
         *
         * In back trace
         * Loop through all elements:
         *     if element is not used:
         *         pick it
         *         mark used
         *         recurse
         *         undo (unmark + remove)
         */
        int[] nums = {1, 2, 3};
        List<List<Integer>> result = new ArrayList<>();
        //permute(nums, new boolean[nums.length], new ArrayList<>(), result);
        permute2(nums, 0, new boolean[nums.length], new ArrayList<>(), result);

        for (List<Integer> perm : result) {
            System.out.println(perm);
        }
    }
    static void permute(int[] nums, boolean[] used, ArrayList<Integer> path, List<List<Integer>> result) {

        //base condition
        if(path.size() == nums.length) {
            result.add(new ArrayList<>(path));
            return;
        }
        for(int i = 0; i < nums.length; i++) {
            if (used[i]) continue;
            path.add(nums[i]);
            used[i] = true;

            permute( nums, used, path,  result);
            path.remove(path.size() -1);
            used[i] = false;

        }
        /// time O(n × n!)    n! is total permutaions
        //storage O(n × n!)
        //n! permutations
        //each of size n
    }

    static void permute2(int[] nums, int index, boolean[] used, ArrayList<Integer> path, List<List<Integer>> result) {

        //base condition
        if(index == nums.length) {
            result.add(new ArrayList<>(path));
            return;
        }
        for(int i = 0; i < nums.length; i++) {
            if (used[i]) continue;
            path.add(nums[i]);
            used[i] = true;

            permute2( nums, index+1, used, path,  result);
            path.remove(path.size() -1);
            used[i] = false;

        }
        /// time O(n × n!)    n! is total permutaions
        //storage O(n × n!)
        //n! permutations
        //each of size n
    }

}
