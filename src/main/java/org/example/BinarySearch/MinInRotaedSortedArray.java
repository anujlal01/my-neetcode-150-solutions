package org.example.BinarySearch;

/**
 * Suppose an array of length n sorted in ascending order is rotated between 1 and n times. For example, the array nums = [0,1,2,4,5,6,7] might become:
 * <p>
 * [4,5,6,7,0,1,2] if it was rotated 4 times.
 * [0,1,2,4,5,6,7] if it was rotated 7 times.
 * Notice that rotating an array [a[0], a[1], a[2], ..., a[n-1]] 1 time results in the array [a[n-1], a[0], a[1], a[2], ..., a[n-2]].
 * <p>
 * Given the sorted rotated array nums of unique elements, return the minimum element of this array.
 * <p>
 * You must write an algorithm that runs in O(log n) time.
 * <p>
 * Example 1:
 * <p>
 * Input: nums = [3,4,5,1,2]
 * Output: 1
 * Explanation: The original array was [1,2,3,4,5] rotated 3 times.
 * Example 2:
 * <p>
 * Input: nums = [4,5,6,7,0,1,2]
 * Output: 0
 * Explanation: The original array was [0,1,2,4,5,6,7] and it was rotated 4 times.
 */

public class MinInRotaedSortedArray {

    /*algorith
in a rotated sorted array:
1. The minimum element is the only element where the order breaks
2.  i.e., it's the pivot point.. ie pivot is the minimum

Algorithm
Initialize:
low = 0, high = n - 1

While low < high:
Step 1: Compute mid
mid = low + (high - low) / 2

Case 1: nums[mid] > nums[high]
[... bigger values ... | smaller values ...]
            mid              high
Minimum is in the right half
So:
low = mid + 1

Case 2: nums[mid] <= nums[high]
[... smaller values ...]
      mid        high
Minimum is in the left half (including mid)
So:
high = mid


     */
    /*
    example
    nums = [4,5,6,7,8,9,0,1,2]
index =  0 1 2 3 4 5 6 7 8

Goal: find minimum (pivot)

Initial State
low = 0
high = 8  → nums[high] = 2
Iteration 1
Compute mid
mid = (0 + 8) / 2 = 4
nums[mid] = 8
nums[high] = 2
Compare
8 > 2  → mid is in LEFT (big values)
Decision
Minimum must be to the RIGHT of mid
→ eliminate [0..4]
→ low = mid + 1 = 5

New Search Space
[9, 0, 1, 2]
 index 5 6 7 8
Iteration 2
Compute mid
low = 5, high = 8
mid = (5 + 8) / 2 = 6
nums[mid] = 0
nums[high] = 2
Compare
0 <= 2  → mid is in RIGHT (sorted portion)
Decision
Minimum is at mid OR to the LEFT
→ keep mid
→ high = mid = 6
New Search Space
[9, 0]
 index 5 6
Iteration 3
Compute mid
low = 5, high = 6
mid = (5 + 6) / 2 = 5
nums[mid] = 9
nums[high] = 0
Compare
9 > 0  → mid is in LEFT portion
Decision
Minimum must be to the RIGHT
→ low = mid + 1 = 6
Final State
low = 6, high = 6

Loop stops.

Answer
nums[6] = 0

     */

    public int findMin(int[] nums) {
        int low = 0, high = nums.length - 1;

        while (low < high) {
            int mid = low + (high - low) / 2;

            if (nums[mid] > nums[high]) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }

        return nums[low];
    }

}
