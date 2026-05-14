package org.example.intervals;
/*
You are given an array of non-overlapping intervals intervals where intervals[i] = [starti, endi]
represent the start and the end of the ith interval and intervals is sorted in ascending o
rder by starti. You are also given an interval newInterval = [start, end] that represents
the start and end of another interval.

Insert newInterval into intervals such that intervals is still sorted in
ascending order by starti and intervals still does not have any overlapping intervals
(merge overlapping intervals if necessary).

Return intervals after the insertion.

Example 1:

Input: intervals = [[1,3],[6,9]], newInterval = [2,5]
Output: [[1,5],[6,9]]
Example 2:

Input: intervals = [[1,2],[3,5],[6,7],[8,10],[12,16]], newInterval = [4,8]
Output: [[1,2],[3,10],[12,16]]
Explanation: Because the new interval [4,8] overlaps with [3,5],[6,7],[8,10].
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class InsertInterval {
    /*
    The key insight is that every interval in the list falls into exactly one of three buckets relative to newInterval:
Bucket 1 — Completely to the LEFT → no overlap, new interval hasn't started yet

Condition: interval.end < newInterval.start
Action: keep as-is, add to result

Bucket 2 — OVERLAPPING → the intervals touch or intersect

Condition: anything not in Bucket 1 or 3
Action: merge by taking min(starts) and max(ends), expanding newInterval greedily

Bucket 3 — Completely to the RIGHT → no overlap, new interval is already done

Condition: interval.start > newInterval.end
Action: insert the (now fully merged) newInterval first, then keep rest as-is


     */


    public static int[][] insert(int[][] intervals, int[] newInterval) {
        List<int[]> result = new ArrayList<>();
        int i = 0;
        int n = intervals.length;



        // Bucket 1: intervals completely to the LEFT
        while (i < n && intervals[i][1] < newInterval[0]) {
            result.add(intervals[i]);
            i++;
        }

        // Bucket 2: OVERLAPPING intervals — merge greedily
        while (i < n && intervals[i][0] <= newInterval[1]) {
            newInterval[0] = Math.min(newInterval[0], intervals[i][0]);
            newInterval[1] = Math.max(newInterval[1], intervals[i][1]);
            i++;
        }
        result.add(newInterval); // add the fully merged interval or passed new interval if there is no merge

        // Bucket 3: intervals completely to the RIGHT
        while (i < n) {
            result.add(intervals[i]);
            i++;
        }

        return result.toArray(new int[result.size()][]);
    }

    // Helper to print intervals nicely
    public static String format(int[][] intervals) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < intervals.length; i++) {
            sb.append(Arrays.toString(intervals[i]));
            if (i < intervals.length - 1) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }


    //single while loop
    public static int[][] insertSingleWhileLoop(int[][] intervals, int[] newInterval) {
        List<int[]> result = new ArrayList<>();
        boolean inserted = false;

        for (int i = 0; i < intervals.length; i++) {

            // Bucket 1: current interval is completely to the LEFT
            if (intervals[i][1] < newInterval[0]) {
                result.add(intervals[i]);

                // Bucket 2: current interval is completely to the RIGHT
                // — newInterval is finalized, insert it first (only once)
            } else if (intervals[i][0] > newInterval[1]) {
                if (!inserted) {
                    result.add(newInterval);
                    inserted = true;
                }
                result.add(intervals[i]);

                // Bucket 3: OVERLAP — expand newInterval greedily
            } else {
                newInterval[0] = Math.min(newInterval[0], intervals[i][0]);
                newInterval[1] = Math.max(newInterval[1], intervals[i][1]);
            }
        }

        // If newInterval was never inserted (e.g. goes at the end), add it now
        if (!inserted) {
            result.add(newInterval);
        }

        return result.toArray(new int[result.size()][]);
    }

    public static void main(String[] args) {

        // Example 1: newInterval overlaps with first interval
        int[][] intervals1 = {{1, 3}, {6, 9}};
        int[] newInterval1 = {2, 5};
        System.out.println("Example 1:");
        System.out.println("  Input:    " + format(intervals1) + ", newInterval = " + Arrays.toString(newInterval1));
        System.out.println("  Output:   " + format(insert(intervals1, newInterval1)));
        System.out.println("  Expected: [[1, 5], [6, 9]]");

        System.out.println();

        // Example 2: newInterval overlaps with multiple intervals
        int[][] intervals2 = {{1, 2}, {3, 5}, {6, 7}, {8, 10}, {12, 16}};
        int[] newInterval2 = {4, 8};
        System.out.println("Example 2:");
        System.out.println("  Input:    " + format(intervals2) + ", newInterval = " + Arrays.toString(newInterval2));
        System.out.println("  Output:   " + format(insert(intervals2, newInterval2)));
        System.out.println("  Expected: [[1, 2], [3, 10], [12, 16]]");

        System.out.println();

        // Example 3: newInterval goes at the very beginning
        int[][] intervals3 = {{3, 5}, {7, 9}};
        int[] newInterval3 = {1, 2};
        System.out.println("Example 3 (insert at beginning):");
        System.out.println("  Input:    " + format(intervals3) + ", newInterval = " + Arrays.toString(newInterval3));
        System.out.println("  Output:   " + format(insert(intervals3, newInterval3)));
        System.out.println("  Expected: [[1, 2], [3, 5], [7, 9]]");

        System.out.println();

        // Example 4: newInterval goes at the very end
        int[][] intervals4 = {{1, 3}, {5, 7}};
        int[] newInterval4 = {9, 12};
        System.out.println("Example 4 (insert at end):");
        System.out.println("  Input:    " + format(intervals4) + ", newInterval = " + Arrays.toString(newInterval4));
        System.out.println("  Output:   " + format(insert(intervals4, newInterval4)));
        System.out.println("  Expected: [[1, 3], [5, 7], [9, 12]]");

        System.out.println();

        // Example 5: newInterval swallows everything
        int[][] intervals5 = {{1, 3}, {5, 7}, {9, 11}};
        int[] newInterval5 = {0, 15};
        System.out.println("Example 5 (newInterval swallows all):");
        System.out.println("  Input:    " + format(intervals5) + ", newInterval = " + Arrays.toString(newInterval5));
        System.out.println("  Output:   " + format(insert(intervals5, newInterval5)));
        System.out.println("  Expected: [[0, 15]]");
    }
}

