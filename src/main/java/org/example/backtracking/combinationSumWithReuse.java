package org.example.backtracking;

import java.util.*;

public class combinationSumWithReuse {
/*
LeetCode #39 — Combination Sum.Problem StatementGiven an array of distinct integers candidates
and a targetvinteger target, return all unique combinations where the chosen numbers sum to target.
The same number may be chosen unlimited times (that's the "WithReuse" in your class name).
 */
    public static void main(String[] args) {
        int num[] = {2, 5, 9, 6, 4, 1};
        int sum = 7;
        /*
        expected result
        [2, 2, 2, 1]
        [2, 2, 1, 1, 1]
        [2, 5]
        [2, 4, 1]
        [2, 1, 1, 1, 1, 1]
        [5, 1, 1]
        [6, 1]
        [4, 1, 1, 1]
        [1, 1, 1, 1, 1, 1, 1]
         */
        /** algo
         * Start from an empty path and the original target.
         * path = []
         * target = target value
         * Loop over candidates starting from current index
         * for (int i = index; i < candidates.length; i++)
         * Pick the candidate
         * Add candidates[i] to path
         * Subtract it from target → target = target - candidates[i]
         * Recurse
         * Reuse allowed → keep i the same in recursive call
         * This allows picking the same number multiple times
         * Check target
         * target == 0 → add copy of path to result
         * target < 0 → invalid, backtrack
         * Backtrack
         * Remove last element from path
         * Restore target (implicitly via recursion)
         * Move to next candidate in the loop
         * i + 1 ensures no duplicates and order does not matter
         */
        List<List<Integer>> result = new ArrayList<>();
        int[] nums = {2, 5, 9, 6, 4, 1};
        int target = 7;
        int index =0;
        combinationSum(nums, target, index, new ArrayList<>(), result);

      /*  index = 0;
        result = new ArrayList<>();
        //combinationSumNoReuse(nums, target, index, new ArrayList<>(), result);

        int[] numsSorted  = {1,1, 2, 2,2, 4, 5, 6, 9};
        index =0;
        result = new ArrayList<>();
        combinationSumNoReuSorted(numsSorted, target, index, new ArrayList<>(), result);
*/
        for (List<Integer> comb : result) {
            System.out.println(comb);
        }
    }

    /**
     *
     Upper bound:
     Maximum recursion depth = target / min(candidates) → let's approximate as T
     At each node, you try up to n candidates

     So rough worst-case:
     time:
     n is size of nums
     O(n^T)
     memory:
     K = number of valid combinations (answers)
     T= Maximum recursion depth = target / min(candidates)
     a. so result starage = O(K × T)
     Rb. ecursion stack
     Max depth = target / min(candidates) → O(T)
     */
    static void combinationSum(int[] nums, int target, int index,
                               List<Integer> path, List<List<Integer>> result) {

         if(target ==0 ) {
             result.add(new ArrayList(path));
             return;
         }

         for(int i = index; i< nums.length; i++) {
             if (nums[i] <= target) {
                 path.add(nums[i]);
                 //this will incorrect answer
                 //target = target - nums[i];
                 combinationSum(nums,  target - nums[i], i, path,  result);
                 path.remove(path.size() - 1);
             }
         }
    }

    /**
     *
     */
    static void combinationSumNoReuse(int[] nums, int target, int index, List<Integer> path, List<List<Integer>> result) {

        if(target ==0 ) {
            result.add(new ArrayList(path));
            return;
        }

        for(int i = index; i< nums.length; i++) {
            if (nums[i] <= target) {
                path.add(nums[i]);
                //this will incorrect answer
                //target = target - nums[i];
                combinationSumNoReuse(nums,  target - nums[i], i+1, path,  result);
                path.remove(path.size() - 1);
            }
        }
    }

    static void combinationSumNoReuSorted(int[] nums, int target, int index, List<Integer> path, List<List<Integer>> result) {

        if(target ==0 ) {
            result.add(new ArrayList(path));
            return;
        }

        for(int i = index; i< nums.length; i++) {
            if (i > index && nums[i] == nums[i - 1]) continue;
            // 🔴 optimization (important)
            if (nums[i] > target) break;

            if (nums[i] <= target) {
                path.add(nums[i]);
                //this will incorrect answer
                //target = target - nums[i];
                combinationSumNoReuSorted(nums,  target - nums[i], i+1, path,  result);
                path.remove(path.size() - 1);
            }
        }
    }


    //brute force

    static List<List<Integer>> combinationSumBrute(int[] nums, int target) {
        int n = nums.length;
        Set<List<Integer>> resultSet = new HashSet<>();

        // Generate all subsets (2^n)
        for (int mask = 0; mask < (1 << n); mask++) {
            List<Integer> subset = new ArrayList<>();
            int sum = 0;

            for (int i = 0; i < n; i++) {
                // Check if ith bit is set
                if ((mask & (1 << i)) != 0) {
                    subset.add(nums[i]);
                    sum += nums[i];
                }
            }

            if (sum == target) {
                // Sort subset to normalize order for duplicates
                Collections.sort(subset);
                resultSet.add(subset); // remove duplicate combinations
            }
        }

        return new ArrayList<>(resultSet);
    }


}

