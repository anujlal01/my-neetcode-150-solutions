package org.example.intervals;
/*
Given an array of intervals intervals where intervals[i] = [starti, endi],
return the minimum number of intervals you need to remove to make the rest of the intervals non-overlapping.

Example 1:

Input: intervals = [[1,2],[2,3],[3,4],[1,3]]
Output: 1
Explanation: [1,3] can be removed and the rest of the intervals are non-overlapping.
Example 2:

Input: intervals = [[1,2],[1,2],[1,2]]
Output: 2
Explanation: You need to remove two [1,2] to make the rest of the intervals non-overlapping.
Example 3:

Input: intervals = [[1,2],[2,3]]
Output: 0
Explanation: You don't need to remove any of the intervals since they're already non-overlapping.
 */

import java.util.Arrays;

public class RemoveOverlapIntervals {

    /*
    You have a list of intervals and need to find the minimum number of removals to make the rest non-overlapping.
The key insight is: instead of thinking "which ones do I remove?", flip it —
think "what's the maximum number of intervals I can keep?" Then:

answer = total intervals − maximum you can keep


The Algorithm (Greedy)
This is a classic greedy problem. The strategy is:

1. Always keep the interval with the smallest end time.

Why? Because an interval that ends earlier leaves more room for future intervals to fit without overlapping.
Greedily picking the earliest-ending interval maximizes how many we can keep.

Steps:
1. Sort by end time — earlier endings come first
2. Iterate — track the end of the last kept interval
3, No overlap → current.start >= lastEnd → keep it, update lastEnd
4. Overlap → current.start < lastEnd → remove it, increment counter


Walking Through the Examples
Example 1: [[1,2],[2,3],[3,4],[1,3]]
After sorting by end → [[1,2],[2,3],[1,3],[3,4]]
Current         lastEnd         current.start >= lastEnd?       Action                  Removed
[1,2]           -∞              ✅                              Keep → lastEnd = 2       0
[2,3]           2               2 >= 2 ✅                       Keep → lastEnd = 3       0
[1,3]           3               1 >= 3 ❌                       Remove                   1
[3,4]           3               3 >= 3 ✅                       Keep → lastEnd = 4       1
✅ Result: 1

Example 2: [[1,2],[1,2],[1,2]]
After sorting by end → [[1,2],[1,2],[1,2]] (unchanged)
Current         lastEnd         current.start >= lastEnd?       Action              Removed
[1,2]           -∞              ✅                              Keep → lastEnd = 2   0
[1,2]           2               1 >= 2 ❌                       Remove               1
[1,2]           2               1 >= 2 ❌                        Remove
*/


    public static int eraseOverlapIntervals(int[][] intervals) {
        if (intervals.length == 0) return 0;

        // Step 1: Sort by END time (greedy choice)
        Arrays.sort(intervals, (a, b) -> a[1] - b[1]);

        int removed = 0;
        int lastEnd = intervals[0][1]; // keep the first interval (earliest end)

        // Step 2: Iterate from second interval onward
        for (int i = 1; i < intervals.length; i++) {
            if (intervals[i][0] >= lastEnd) {
                // No overlap — keep it, update lastEnd
                lastEnd = intervals[i][1];
            } else {
                // Overlap — remove it (greedy: we already kept the one with smaller end)
                removed++;
            }
        }

        return removed;
    }

    public static void main(String[] args) {

        // Example 1: remove [1,3]
        int[][] intervals1 = {{1, 2}, {2, 3}, {3, 4}, {1, 3}};
        System.out.println("Example 1:");
        System.out.println("  Output:   " + eraseOverlapIntervals(intervals1));
        System.out.println("  Expected: 1");

        System.out.println();

        // Example 2: remove two duplicates
        int[][] intervals2 = {{1, 2}, {1, 2}, {1, 2}};
        System.out.println("Example 2 (all duplicates):");
        System.out.println("  Output:   " + eraseOverlapIntervals(intervals2));
        System.out.println("  Expected: 2");

        System.out.println();

        // Example 3: no removal needed
        int[][] intervals3 = {{1, 2}, {2, 3}};
        System.out.println("Example 3 (no removal needed):");
        System.out.println("  Output:   " + eraseOverlapIntervals(intervals3));
        System.out.println("  Expected: 0");

        System.out.println();

        // Example 4: one interval swallows others
        int[][] intervals4 = {{1, 100}, {2, 3}, {4, 6}, {7, 9}};
        System.out.println("Example 4 (one giant interval):");
        System.out.println("  Output:   " + eraseOverlapIntervals(intervals4));
        System.out.println("  Expected: 1");

        System.out.println();

        // Example 5: heavy overlapping
        int[][] intervals5 = {{1, 4}, {2, 5}, {3, 6}, {4, 7}};
        System.out.println("Example 5 (heavy overlap):");
        System.out.println("  Output:   " + eraseOverlapIntervals(intervals5));
        System.out.println("  Expected: 2");
    }
}
