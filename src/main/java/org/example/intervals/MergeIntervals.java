package org.example.intervals;
/*
Given an array of intervals where intervals[i] = [starti, endi],
merge all overlapping intervals, and return an array of the non-overlapping
intervals that cover all the intervals in the input.

Example 1:

Input: intervals = [[1,3],[2,6],[8,10],[15,18]]
Output: [[1,6],[8,10],[15,18]]
Explanation: Since intervals [1,3] and [2,6] overlaps, merge them into [1,6].
Example 2:

Input: intervals = [[1,4],[4,5]]
Output: [[1,5]]
Explanation: Intervals [1,4] and [4,5] are considered overlapping.

 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MergeIntervals {
    /*
    You have an unsorted (or sorted) list of intervals and need to merge all overlapping ones,
    returning a clean list with no overlaps.

Step 1 — Sort by start time. This guarantees that any interval that could overlap with the current one comes right after it.
Step 2 — Iterate and compare each interval against the last interval in the result list:

No overlap → current.start > last.end → just append current to result
Overlap → current.start <= last.end → merge by expanding last.end = max(last.end, current.end)


Walking Through the Examples
Example 1: [[1,3],[2,6],[8,10],[15,18]]
Already sorted. Start with [1,3] in result.
Current     Last in result      Overlap?        Action
[2,6]       [1,3]               2 <= 3 ✅        Merge → expand end: [1, max(3,6)] = [1,6]
[8,10]      [1,6]               8 <= 6 ❌        No overlap → append [8,10]
[15,18]     [8,10]              15 <= 10 ❌      No overlap → append [15,18]
✅ Result: [[1,6],[8,10],[15,18]]

Example 2: [[1,4],[4,5]]
Already sorted. Start with [1,4] in result.
Current     Last in result          Overlap?        Action
[4,5]       [1,4]                   4 <= 4 ✅        Merge → expand end: [1, max(4,5)] = [1,5]
✅ Result: [[1,5]]


     */


    public static int[][] merge(int[][] intervals) {
        // Step 1: Sort by start time
        Arrays.sort(intervals, (a, b) -> a[0] - b[0]);

        List<int[]> result = new ArrayList<>();

        for (int[] current : intervals) {
            // If result is empty OR no overlap with last interval
            if (result.isEmpty() || current[0] > result.get(result.size() - 1)[1]) {
                result.add(current);
            } else {
                // Overlap — merge by expanding the end of the last interval
                result.get(result.size() - 1)[1] =
                        Math.max(result.get(result.size() - 1)[1],
                                current[1]);
            }
        }

        return result.toArray(new int[result.size()][]);
    }

    public static String format(int[][] intervals) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < intervals.length; i++) {
            sb.append(Arrays.toString(intervals[i]));
            if (i < intervals.length - 1) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }

    public static void main(String[] args) {

        // Example 1: basic merge
        int[][] intervals1 = {{1, 3}, {2, 6}, {8, 10}, {15, 18}};
        System.out.println("Example 1:");
        System.out.println("  Output:   " + format(merge(intervals1)));
        System.out.println("  Expected: [[1, 6], [8, 10], [15, 18]]");

        System.out.println();

        // Example 2: touching intervals
        int[][] intervals2 = {{1, 4}, {4, 5}};
        System.out.println("Example 2 (touching intervals):");
        System.out.println("  Output:   " + format(merge(intervals2)));
        System.out.println("  Expected: [[1, 5]]");

        System.out.println();

        // Example 3: unsorted input
        int[][] intervals3 = {{1, 4}, {0, 2}, {3, 5}};
        System.out.println("Example 3 (unsorted input):");
        System.out.println("  Output:   " + format(merge(intervals3)));
        System.out.println("  Expected: [[0, 5]]");

        System.out.println();

        // Example 4: one interval swallows another
        int[][] intervals4 = {{1, 10}, {2, 3}, {4, 6}};
        System.out.println("Example 4 (swallowed intervals):");
        System.out.println("  Output:   " + format(merge(intervals4)));
        System.out.println("  Expected: [[1, 10]]");

        System.out.println();

        // Example 5: no merging needed
        int[][] intervals5 = {{1, 2}, {5, 6}, {9, 10}};
        System.out.println("Example 5 (no merging needed):");
        System.out.println("  Output:   " + format(merge(intervals5)));
        System.out.println("  Expected: [[1, 2], [5, 6], [9, 10]]");
    }
}

