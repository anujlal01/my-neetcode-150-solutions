package org.example.BitManipulation;

/*
Given a non-empty array of integers nums, every element appears twice except for one. Find that single one.

You must implement a solution with a linear runtime complexity and use only constant extra space.

Example 1:

Input: nums = [2,2,1]
Output: 1
Example 2:

Input: nums = [4,1,2,1,2]
Output: 4
Example 3:

Input: nums = [1]
Output: 1
 */
public class SingleNumber {
    /*
    do xor of all the numbers
    a ^ a = 0  Same numbers cancel each other out
    a ^ 0 = a Any number XOR zero stays itself

    Step-by-Step Walkthrough
Example: nums = [4, 1, 2, 1, 2]
We keep one variable result = 0 and XOR every number into it one by one.
Start:      result = 0

Step 1:     result = 0 ^ 4  =  4
Step 2:     result = 4 ^ 1  =  5
Step 3:     result = 5 ^ 2  =  7
Step 4:     result = 7 ^ 1  =  6   ← the second 1 cancels the first 1
Step 5:     result = 6 ^ 2  =  4   ← the second 2 cancels the first 2

Answer: 4 ✅

XOR doesn't care about order. You can rearrange the elements mentally:

     */


    public static int singleNumber(int[] nums) {
        int result = 0;
        for (int num : nums) {
            result ^= num;
        }
        return result;
    }

    public static void main(String[] args) {
        // Test Case 1
        int[] nums1 = {2, 2, 1};
        System.out.println("Test 1: " + singleNumber(nums1)); // Expected: 1

        // Test Case 2
        int[] nums2 = {4, 1, 2, 1, 2};
        System.out.println("Test 2: " + singleNumber(nums2)); // Expected: 4

        // Test Case 3
        int[] nums3 = {1};
        System.out.println("Test 3: " + singleNumber(nums3)); // Expected: 1
    }
}
