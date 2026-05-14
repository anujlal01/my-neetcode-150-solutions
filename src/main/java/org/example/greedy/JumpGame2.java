package org.example.greedy;

/*
Given an array of non-negative integers nums, you are initially positioned at the first index of the array.

Each element in the array represents your maximum jump length at that position.

Your goal is to reach the last index in the minimum number of jumps.

You can assume that you can always reach the last index.

Example 1:

Input: nums = [2,3,1,1,4]
Output: 2
Explanation: The minimum number of jumps to reach the last index is 2. Jump 1 step from index 0 to 1, then 3 steps to the last index.
Example 2:

Input: nums = [2,3,0,1,4]
Output: 2

 */
public class JumpGame2 {

    /*
    Think of each jump as covering a window of indices. Within your current window,
    you greedily find the furthest any index can reach — that becomes your next window.
    Every time you're forced to move to the next window, that costs one jump.

Three variables is all you need:

jumps — count of jumps taken so far
currentEnd — the last index reachable within the current jump window
farthest — the furthest index reachable from anything inside the current window

imp point: currentEnd only updated when you finish a range ie when i > current end
 an dthat time currentEnd becomes fathest

Input nums = [2,3,1,1,4]
Step-by-step:
i	nums[i]	        farthest = max(farthest, i + nums[i])	currentEnd	jumps
0	2	                max(0, 0+2) = 2	                    0 → 2 (jump)	1
1	3	                max(2, 1+3) = 4	                    2	            1
2	1	                max(4, 2+1) = 4	                    2 → 4 (jump)	2      -- here current end jumps as i =previoius currentend

Stop early since we reached/passed last index.


Input:
nums = [2,3,0,1,4]
i	nums[i]	        farthest	currentEnd	jumps
0	2	            2	        0 → 2	    1
1	3	            4	        2	        1
2	0	            4	        2 → 4	    2

You are NOT jumping step-by-step greedily
You are scanning a range and choosing the best possible next range

Equivalent to:

“Among all positions reachable in k jumps, pick the one that maximizes reach for k+1 jumps”

Time: O(n)
Space: O(1)
     */


    /**
     * Returns the minimum number of jumps needed to reach the last index.
     * <p>
     * Greedy strategy:
     * - currentEnd = end of the range reachable with current number of jumps
     * - farthest   = farthest index we can reach by extending from current range
     * <p>
     * We iterate through the array and expand the reachable range.
     * When we reach currentEnd, it means we must "take a jump",
     * and we update currentEnd to farthest.
     */
    public static int jump(int[] nums) {
        // Edge case: if array has size 1, we're already at the last index
        if (nums == null || nums.length <= 1) {
            return 0;
        }

        int jumps = 0;       // Number of jumps taken so far
        int currentEnd = 0;  // End of current jump range (boundary)
        int farthest = 0;    // Farthest index reachable from current range

        // We iterate only till n - 2 because:
        // once we reach the last index, no more jumps are needed
        for (int i = 0; i < nums.length - 1; i++) {

            // Update the farthest reachable index from current position
            // This represents: "if I jump from any index in current range,
            // what's the maximum I can reach?"
            farthest = Math.max(farthest, i + nums[i]);

            // If we've reached the end of the current range,
            // we must take a jump to continue
            if (i == currentEnd) {
                jumps++;  // we are committing to a jump

                // Move the boundary to the farthest reachable index
                // This defines the next range we can explore
                currentEnd = farthest;

                // Optional optimization:
                // if currentEnd already reaches or exceeds last index, we can stop early
                if (farthest >= nums.length - 1) {
                    break;
                }
            }
        }

        return jumps;
    }

    // Simple main method to test the implementation
    public static void main(String[] args) {
        int[] nums1 = {2, 3, 1, 1, 4};
        int[] nums2 = {2, 3, 0, 1, 4};

        System.out.println("Input: [2,3,1,1,4]");
        System.out.println("Minimum jumps: " + jump(nums1)); // Expected: 2

        System.out.println();

        System.out.println("Input: [2,3,0,1,4]");
        System.out.println("Minimum jumps: " + jump(nums2)); // Expected: 2
    }

}
