package org.example.snowflake;

/*
LeetCode 2449: Minimum Number of Operations to Make Arrays Similar
You are given two integer arrays nums and target, both of the same length.
 In one operation, you can choose any two indices i and j in nums and perform:

nums[i] += 2
nums[j] -= 2

Your goal is to make nums identical to target (as a multiset — same values, any order).
Return the minimum number of operations needed to do so.

Split nums and target into odd/even groups
2. Sort each group independently
3. Pair sorted groups positionally, sum absolute differences
4. Divide total by 4 → that's the answer


example

nums = [1, 2, 5], target = [3, 4, 1]
Step 1: Separate:  nums odds   → [1, 5]    nums evens   → [2]
                   target odds → [3, 1]    target evens → [4]
Step 2: Sort each group:
nums odds sorted   → [1, 5]    nums evens sorted   → [2]
target odds sorted → [1, 3]    target evens sorted → [4]

Step 3: Compute differences:
Odds:
  |1 - 1| = 0
  |5 - 3| = 2
  subtotal = 2

Evens:
  |2 - 4| = 2
  subtotal = 2

Total = 2 + 2 = 4

Step 4: Divide by 4:
Answer = 4 / 4 = 1

One operation: nums[1] -= 2, nums[2] += 2 → [1, 4, 3] which as a multiset matches [1, 3, 4] ✓
 */

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MakeArraySame {

    public long makeSimilar(int[] nums, int[] target) {

        // Step 1: Separate nums into odd and even groups
        List<Integer> numsOdd = new ArrayList<>();
        List<Integer> numsEven = new ArrayList<>();
        for (int n : nums) {
            if (n % 2 == 0) numsEven.add(n);
            else numsOdd.add(n);
        }

        // Step 2: Separate target into odd and even groups
        List<Integer> targetOdd = new ArrayList<>();
        List<Integer> targetEven = new ArrayList<>();
        for (int t : target) {
            if (t % 2 == 0) targetEven.add(t);
            else targetOdd.add(t);
        }

        // Step 3: Sort all four groups
        // Greedy: smallest pairs with smallest to minimize total distance
        Collections.sort(numsOdd);
        Collections.sort(numsEven);
        Collections.sort(targetOdd);
        Collections.sort(targetEven);

        // Step 4: Sum absolute differences for odd group
        long totalDiff = 0;
        for (int i = 0; i < numsOdd.size(); i++) {
            totalDiff += Math.abs(numsOdd.get(i) - targetOdd.get(i));
        }

        // Step 5: Sum absolute differences for even group
        for (int i = 0; i < numsEven.size(); i++) {
            totalDiff += Math.abs(numsEven.get(i) - targetEven.get(i));
        }

        // Step 6: Divide by 4
        // /2 because step size is 2 (not 1)
        // /2 again because each operation fixes two elements at once
        return totalDiff / 4;
    }

    public static void main(String[] args) {
        MakeArraySame sol = new MakeArraySame();

        // Test 1: all evens, answer = 2
        // nums   sorted evens: [6, 8, 12]
        // target sorted evens: [2, 10, 14]
        // diffs: 4 + 2 + 2 = 8 → 8/4 = 2
        int[] nums1 = {8, 12, 6};
        int[] target1 = {2, 14, 10};
        System.out.println("Test 1: " + sol.makeSimilar(nums1, target1)); // expect 2

        // Test 2: mix of odds and evens, answer = 1
        // odds:  [1,5] vs [1,3] → diff = 0+2 = 2
        // evens: [2]   vs [4]   → diff = 2
        // total = 4 → 4/4 = 1
        int[] nums2 = {1, 2, 5};
        int[] target2 = {3, 4, 1};
        System.out.println("Test 2: " + sol.makeSimilar(nums2, target2)); // expect 1

        // Test 3: already similar, answer = 0
        int[] nums3 = {1, 2, 3};
        int[] target3 = {1, 2, 3};
        System.out.println("Test 3: " + sol.makeSimilar(nums3, target3)); // expect 0

        // Test 4: larger example
        // nums   = [3, 12, 6, 3]
        // target = [1, 6,  8, 14]
        // odds:  [3,3] vs [1,3] → diffs: 2+0 = 2
        // evens: [6,12] vs [6,8] → diffs: 0+4 = 4  wait, sorted: [6,12] vs [6,8]
        // actually target evens sorted: [6,8,14] — let me recount
        // nums evens: [12,6] → sorted [6,12]
        // target evens: [6,8,14] — but that's 3 evens vs 2 evens, so let me fix
        int[] nums4 = {3, 12, 6, 4};
        int[] target4 = {1, 6, 8, 14};
        // odds:  [3] vs [1]     → diff = 2
        // evens: [4,6,12] vs [6,8,14] → diffs: 2+2+2 = 6
        // total = 8 → 8/4 = 2
        System.out.println("Test 4: " + sol.makeSimilar(nums4, target4)); // expect 2
    }
}

