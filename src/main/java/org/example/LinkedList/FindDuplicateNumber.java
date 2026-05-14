package org.example.LinkedList;

/**
 * Given an array of integers nums containing n + 1 integers where each integer is in the range [1, n] inclusive.
 * <p>
 * There is only one repeated number in nums, return this repeated number.
 * <p>
 * You must solve the problem without modifying the array nums and uses only constant extra space.
 * <p>
 * Example 1:
 * <p>
 * Input: nums = [1,3,4,2,2]
 * Output: 2
 * Example 2:
 * <p>
 * Input: nums = [3,1,3,4,2]
 * Output: 3
 */
public class FindDuplicateNumber {
    /*
    create link list an dthen see whether cycle exist
    for example
    nums = [1,3,4,2,2]
    index:  0 1 2 3 4

Build “next pointers”:
    0 → 1   ie node0 next points to node1
    1 → 3   ie node1 next points to node3
    2 -> 4
    3 → 2
    4 → 2  (cycle here)

    0 → 1 → 3 → 2  →   4
                ↑      ↓
                 ← ← ← <

Cycle starts at 2 → duplicate number
     */

   //as per requirement there are n+1 integers and number is in the range 1,n so ONE NUMBER IS REPETED>
    //so cycle must exist. there is no check whether cycle doesnt exist.

    public int findDuplicate(int[] nums) {
        // Phase 1: find intersection
        int slow = nums[0];
        int fast = nums[0];

        do {
            slow = nums[slow];
            fast = nums[nums[fast]];
        } while (slow != fast);   //cycle must exist. thats why this will exit.

        //phase1 tells that some where in loop they become eaual. but that not the starting point.

        // Phase 2: find entrance as they move one step at a time.
        slow = nums[0];

        while (slow != fast) {
            slow = nums[slow];
            fast = nums[fast];
        }

        return slow;
    }
}

