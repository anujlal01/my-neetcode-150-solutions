package org.example.BitManipulation;
/*
Given an array nums containing n distinct numbers in the range [0, n], return the only number in the range that is missing from the array.

Example 1:

Input: nums = [3,0,1]
Output: 2
Explanation: n = 3 since there are 3 numbers, so all numbers are in the range [0,3]. 2 is the missing number in the range since it does not appear in nums.
Example 2:

Input: nums = [0,1]
Output: 2
Explanation: n = 2 since there are 2 numbers, so all numbers are in the range [0,2]. 2 is the missing number in the range since it does not appear in nums.
Example 3:

Input: nums = [9,6,4,2,3,5,7,0,1]
Output: 8
Explanation: n = 9 since there are 9 numbers, so all numbers are in the range [0,9]. 8 is the missing number in the range since it does not appear in nums.
Constraints:


 */

import java.util.Arrays;

public class missingNumber {
    /*
    nums = [3,0,1]
n = 3

Expected range:
0,1,2,3

Now XOR everything:
(0 ^ 1 ^ 2 ^ 3) ^ (3 ^ 0 ^ 1)

Rearrange:
0 ^ 0
1 ^ 1
3 ^ 3

All cancel:
= 2

Missing number is:
2


Algorith:
Step 1
XOR all indices from 0 to n

Step 2
XOR all array values

Matching numbers cancel out.
Remaining value = missing number.
     */


    /*
     * Function to find the missing number.
     *
     * Uses XOR properties:
     *
     * a ^ a = 0
     * a ^ 0 = a
     *
     * Matching numbers cancel each other.
     */
    public static int missingNumber(int[] nums) {

        /*
         * Length of array.
         *
         * Numbers should be from 0 to n.
         *
         * we are given number in thr rang [0,n] ie we suppose dto have n+1 number but 1 number is missing
         */
        int n = nums.length;

        /*
         * Start XOR with n.
         * Why?
         * Indices only go from 0 to n-1,
         *
         * we are given n number
         */
        int xor = n;

        /*
         * XOR both:
         * 1. array indices
         * 2. array values
         *
         * Matching values cancel out.
         */
        for (int i = 0; i < n; i++) {
            xor = xor ^ i ^ nums[i];
            /*
             * Example:
             *
             * xor ^= i ^ nums[i]
             *
             * means:
             *
             * xor = xor ^ i ^ nums[i]
             */
        }

        /*
         * Remaining value is the missing number.
         */
        return xor;
    }

    public static void main(String[] args) {

        /*
         * Example 1
         */
        int[] nums1 = {3, 0, 1};

        System.out.println("Example 1");
        System.out.println("Input : " + Arrays.toString(nums1));

        int result1 = missingNumber(nums1);

        System.out.println("Missing Number: " + result1);

        System.out.println();

        /*
         * Example 2
         */
        int[] nums2 = {0, 1};

        System.out.println("Example 2");
        System.out.println("Input : " + Arrays.toString(nums2));

        int result2 = missingNumber(nums2);

        System.out.println("Missing Number: " + result2);

        System.out.println();

        /*
         * Example 3
         */
        int[] nums3 = {9, 6, 4, 2, 3, 5, 7, 0, 1};

        System.out.println("Example 3");
        System.out.println("Input : " + Arrays.toString(nums3));

        int result3 = missingNumber(nums3);

        System.out.println("Missing Number: " + result3);
    }
}

