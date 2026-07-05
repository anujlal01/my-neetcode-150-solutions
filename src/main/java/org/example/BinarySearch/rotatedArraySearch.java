package org.example.BinarySearch;

public class rotatedArraySearch {
    /*
Even after rotation, at least one half of the array is always sorted.
nums = [4,5,6,7,8,9,0,1,2]
At any index mid, one of these must be true:

Left half [low → mid] is sorted
Right half [mid → high] is sorted
We use this to decide which side to discard.
Algorithm (Step-by-step reasoning)

Let:
low = 0, high = n - 1
While low <= high:
Compute mid = (low + high) / 2
If nums[mid] == target → return mid

Now determine which half is sorted:
Case 1: Left half is sorted
Condition:
nums[low] <= nums[mid]
Now check if target lies in this sorted range:
nums[low] <= target < nums[mid]
If YES → search left → high = mid - 1
If NO → search right → low = mid + 1

Case 2: Right half is sorted
Else:
nums[mid] < nums[high]
Check if target lies here:
nums[mid] < target <= nums[high]
If YES → search right → low = mid + 1
If NO → search left → high = mid - 1

     */
    public int search(int[] nums, int target) {
        int low = 0, high = nums.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (nums[mid] == target) {
                return mid;
            }

            // Left half is sorted
            if (nums[low] <= nums[mid]) {
                if (nums[low] <= target && target < nums[mid]) {
                    high = mid - 1;
                } else {
                    low = mid + 1;
                }
            }
            // Right half is sorted
            else {
                if (nums[mid] < target && target <= nums[high]) {
                    low = mid + 1;
                } else {
                    high = mid - 1;
                }
            }
        }

        return -1;
    }

}
