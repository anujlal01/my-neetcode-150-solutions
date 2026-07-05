package org.example.greedy;

/*
You are given an integer array nums. You are initially positioned at the array's first index,
and each element in the array represents your maximum jump length at that position.

Return true if you can reach the last index, or false otherwise.

Example 1:

Input: nums = [2,3,1,1,4]
Output: true
Explanation: Jump 1 step from index 0 to 1, then 3 steps to the last index.

Example 2:
Input: nums = [3,2,1,0,4]
Output: false
Explanation: You will always arrive at index 3 no matter what.
Its maximum jump length is 0, which makes it impossible to reach the last index.

 */

import java.util.Arrays;

public class jumpGame {

    /*
    at every index
    maxReach = Math.max(  maxReach,   i + nums[i]  )
                    ^^^^^^^^^^   ^^^^^^^^^^^^^
                    number1        number2
                    (previous     (how far I can
                     maxReach)     reach FROM HERE)


          Walkthrough — Example 1: [2, 3, 1, 1, 4]
i       nums[i]         maxReach = max(maxReach, i+nums[i])             i > maxReach?
0       2               max(0, 0+2) = 2                                     No
1       3               max(2, 1+3) = 4                                     No
2       1               max(4, 2+1) = 4                                     No
3       1               max(4, 3+1) = 4                                     No
4       4               max(4, 4+4) = 8                                     No

maxReach (4) >= lastIndex (4) → ✅ true


Walkthrough — Example 2: [3, 2, 1, 0, 4]
i     nums[i]           maxReach = max(maxReach, i+nums[i])             i > maxReach?
0       3               max(0, 0+3) = 3                                 No
1       2               max(3, 1+2) = 3                                 No
2       1               max(3, 2+1) = 3                                 No
3       0               max(3, 3+0) = 3                                 No
4       4               —                                               4 > 3 → STUCK ❌
→ ✅ false
     */


    /**
     * Greedy algorithm — O(n) time, O(1) space
     * <p>
     * Key insight: we don't need to track every path.
     * We only need to know: "what is the furthest index
     * we can possibly reach from everything we've seen so far?"
     * <p>
     * If we encounter an index that exceeds maxReach, we're
     * import java.util.Arrays;
     * <p>
     * public class JumpGame {
     * <p>
     * /**
     * Greedy algorithm — O(n) time, O(1) space
     * <p>
     * Key insight: we don't need to track every path.
     * We only need to know: "what is the furthest index
     * we can possibly reach from everything we've seen so far?"
     * <p>
     * If we encounter an index that exceeds maxReach, we're
     * stranded — no combination of previous jumps can get us there.
     */
    public static boolean canJump(int[] nums) {

        // Edge case: a single-element array is already at the last index
        if (nums.length == 1) return true;

        // maxReach tracks the furthest index reachable at any point.
        // We start at index 0, so our initial reach is 0 (we're just standing here).
        int maxReach = 0;

        for (int i = 0; i < nums.length; i++) {

            // If the current index is beyond what we can reach, we're stuck.
            // No jump sequence could have landed us here — return false immediately.
            if (i > maxReach) return false;

            // From index i, we can jump up to nums[i] steps forward.
            // So the furthest we could reach FROM HERE is i + nums[i].
            // Update maxReach if this is better than anything we've seen before.
            maxReach = Math.max(maxReach, i + nums[i]);

            // Early exit: if we can already reach or pass the last index, no need to continue
            if (maxReach >= nums.length - 1) return true;
        }

        // If we finish the loop without getting stuck, the last index is reachable
        return true;
    }

    public static void main(String[] args) {

        // --- Test 1: Standard reachable case ---
        // From 0→jump 1→jump 3 steps to index 4
        int[] test1 = {2, 3, 1, 1, 4};
        System.out.println("Test 1: " + Arrays.toString(test1));
        System.out.println("Expected: true  | Got: " + canJump(test1));

        // --- Test 2: Index 3 has a 0 — creates an inescapable trap ---
        // maxReach never gets past 3, so index 4 is unreachable
        int[] test2 = {3, 2, 1, 0, 4};
        System.out.println("\nTest 2: " + Arrays.toString(test2));
        System.out.println("Expected: false | Got: " + canJump(test2));

        // --- Test 3: Single element — already at the destination ---
        int[] test3 = {0};
        System.out.println("\nTest 3: " + Arrays.toString(test3));
        System.out.println("Expected: true  | Got: " + canJump(test3));

        // --- Test 4: First element is 0 and array has more elements ---
        // Can't move at all from index 0
        int[] test4 = {0, 2, 3};
        System.out.println("\nTest 4: " + Arrays.toString(test4));
        System.out.println("Expected: false | Got: " + canJump(test4));

        // --- Test 5: Big first jump clears the whole array ---
        // From index 0, jump 10 — way past the last index (4)
        int[] test5 = {10, 0, 0, 0, 1};
        System.out.println("\nTest 5: " + Arrays.toString(test5));
        System.out.println("Expected: true  | Got: " + canJump(test5));

        // --- Test 6: Zeros scattered but still navigable ---
        // 2→skip zero→1→reach end
        int[] test6 = {2, 0, 1, 0, 1};
        System.out.println("\nTest 6: " + Arrays.toString(test6));
        System.out.println("Expected: true  | Got: " + canJump(test6));

        // --- Test 7: All zeros except first — blocked immediately ---
        int[] test7 = {1, 0, 0, 0};
        System.out.println("\nTest 7: " + Arrays.toString(test7));
        System.out.println("Expected: false | Got: " + canJump(test7));
    }

}
