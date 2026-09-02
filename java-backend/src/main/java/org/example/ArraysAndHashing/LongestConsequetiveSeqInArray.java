package org.example.ArraysAndHashing;

import java.util.HashSet;
import java.util.Set;

/*
Given an unsorted array of integers nums, return the length of the longest consecutive elements sequence.

You must write an algorithm that runs in O(n) time.

Example 1:

Input: nums = [100,4,200,1,3,2]
Output: 4
Explanation: The longest consecutive elements sequence is [1, 2, 3, 4]. Therefore its length is 4.

number doesnt need to appear in same seq in given array

Example 2:

Input: nums = [0,3,7,2,5,8,4,6,0,1]
Output: 9
 */
import java.util.*;

public class LongestConsequetiveSeqInArray {

    /*Algorithm
    Put all numbers into a HashSet
    Iterate through each number:
    If num - 1 is NOT in set → start counting
    Expand forward: num + 1, num + 2, ...
    Track max length


example:
nums = [100, 4, 200, 1, 3, 2]
set = {100, 4, 200, 1, 3, 2}
Order doesn’t matter in a set.
Let’s assume iteration order (just for explanation):

100, 4, 200, 1, 3, 2
current = 100
length = 1
set.contains(101)? → false
Sequence ends.
maxLength = max(0,1) = 1

Iteration 2 → num = 4
Check:
set.contains(3) → true
❌ Not a start → skip

....
Iteration 4 → num = 1 ⭐
Check:
set.contains(0) → false
✅ Start of a sequence
Now the important expansion:
current = 1
length = 1
Loop:
2 exists → length = 2
3 exists → length = 3
4 exists → length = 4
5 NOT exists → stop
maxLength = max(1,4) = 4

....do other iterations
     */


    public static int longestConsecutive(int[] nums) {
        Set<Integer> set = new HashSet<>();

        // Step 1: Add all numbers to set
        for (int num : nums) {
            set.add(num);
        }

        int maxLength = 0;

        // Step 2: Iterate through numbers
        for (int num : set) {

            // Only start if it's the beginning of a sequence
            if (!set.contains(num - 1)) {
                int current = num;
                int length = 1;

                // Expand forward
                while (set.contains(current + 1)) {
                    current++;
                    length++;
                }

                maxLength = Math.max(maxLength, length);
            }
        }

        return maxLength;
    }

    public static void main(String[] args) {
        int[] nums = {100, 4, 200, 1, 3, 2};

        int result = longestConsecutive(nums);
        System.out.println("Longest consecutive length: " + result);

        int[] nums2 = {0, 3, 7, 2, 5, 8, 4, 6, 0, 1};
        System.out.println("Longest consecutive length: " + longestConsecutive(nums2));
    }
}