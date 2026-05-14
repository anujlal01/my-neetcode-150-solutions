package org.example.ArraysAndHashing;

import java.util.Arrays;

/*
Given an integer array nums, return an array answer such that answer[i] is equal to the product of all the elements of nums except nums[i].

The product of any prefix or suffix of nums is guaranteed to fit in a 32-bit integer.

You must write an algorithm that runs in O(n) time and without using the division operation.

Example 1:

Input: nums = [1,2,3,4]
Output: [24,12,8,6]
Example 2:

Input: nums = [-1,1,0,-3,3]
Output: [0,0,9,0,0]

 */
public class productOfArrayExceptSelf {

    /* create preffix =  product of everything on right
             suffix = product of everything on right
             answer  prefix * suffix

             example for nums =   [1,  2,  3,  4]
             prefix =  [1,1,2*1, 3*2*1] =[1,1,2,6]
             suffix = [2*3*4, 3*4, 4*1,1]= [24,12,4,1]

             answer =  [1*24, 1*12, 2*4, 6*1] = [24,12,8,6]

     */

    public int[] productExceptSelf(int[] nums) {

      /*  int prefix[] = new int[nums.length];
        int suffix[] = new int[nums.length];
        int result[] = new int [nums.length];

        prefix[0] = 1;
        suffix[nums.length - 1] = 1;

        for (int i = 1; i < nums.length; i++) {
            prefix[i] = prefix[i - 1] * nums[i - 1];
        }

        for (int i = nums.length - 2; i >= 0; i--) {

            suffix[i] = suffix[i + 1] * nums[i+1];
        }

        for (int i = 0; i < nums.length; i++) {
            result[i] = prefix[i] * suffix[i];
        }

        return result;
    } */

        int n = nums.length;
        int[] result = new int[n];

        // pass 1: fill result with prefix products
        result[0] = 1;
        for (int i = 1; i < n; i++)
            result[i] = result[i - 1] * nums[i - 1];

        // pass 2: multiply suffix on the fly
        int suffix = 1;
        for (int i = n - 1; i >= 0; i--) {
            result[i] *= suffix;
            suffix *= nums[i];
        }

        return result;
    }

    public static void main(String[] args) {
        productOfArrayExceptSelf sol = new productOfArrayExceptSelf();

        System.out.println(Arrays.toString(
                sol.productExceptSelf(new int[]{1, 2, 3, 4})));  // [24, 12, 8, 6]

        System.out.println(Arrays.toString(
                sol.productExceptSelf(new int[]{-1, 1, 0, -3, 3})));  // [0, 0, 9, 0, 0]
    }

}
