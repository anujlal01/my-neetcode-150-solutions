package org.example.intervals;
/*
Description Given an array of meeting time intervals consisting of start and end times [[s1,e1],[s2,e2],...] (si < ei), determine if a person could attend all meetings.

Wechat reply the【Video】get the free video lessons , the latest frequent Interview questions , etc. (wechat id :jiuzhang15)

(0,8),(8,10) is not conflict at 8

Example 1

Input: intervals = [(0,30),(5,10),(15,20)]
Output: false
Explanation:
(0,30), (5,10) and (0,30),(15,20) will conflict
Example 2

Input: intervals = [(5,8),(9,15)]
Output: true
Explanation:
Two times will not conflict
 */

import java.util.Arrays;

public class MeetingOverlap {
    /*
    1. Sort by start time
    2.  Compare each interval with the next one — if next.start < current.end,
    there's a conflict
    3. Return false immediately on first conflict, true if none found

That's it — no merging, no counting, just one clean check.

Example 1: [(0,30),(5,10),(15,20)]
After sorting by start → [(0,30),(5,10),(15,20)] (unchanged)
Pair                next.start < current.end?       Conflict?
(0,30) vs (5,10)        5 < 30 ✅                    YES → return false
✅ Result: false

Example 2: [(5,8),(9,15)]
After sorting by start → [(5,8),(9,15)] (unchanged)
Pair                next.start < current.end?           Conflict?
(5,8) vs (9,15)         9 < 8 ❌                         No conflict
✅ Result: true
     */


    public static boolean canAttendMeetings(int[][] intervals) {
        if (intervals.length <= 1) return true;

        // Step 1: Sort by start time
        Arrays.sort(intervals, (a, b) -> a[0] - b[0]);

        // Step 2: Check every adjacent pair for conflict
        for (int i = 0; i < intervals.length - 1; i++) {
            int currentEnd = intervals[i][1];
            int nextStart = intervals[i + 1][0];

            // Strict less-than: touching (e.g. 8,8) is NOT a conflict
            if (nextStart < currentEnd) {
                return false;
            }
        }

        return true;
    }

    public static void main(String[] args) {

        // Example 1: overlapping meetings
        int[][] intervals1 = {{0, 30}, {5, 10}, {15, 20}};
        System.out.println("Example 1:");
        System.out.println("  Output:   " + canAttendMeetings(intervals1));
        System.out.println("  Expected: false");

        System.out.println();

        // Example 2: no conflict
        int[][] intervals2 = {{5, 8}, {9, 15}};
        System.out.println("Example 2 (no conflict):");
        System.out.println("  Output:   " + canAttendMeetings(intervals2));
        System.out.println("  Expected: true");

        System.out.println();

        // Example 3: touching intervals — back-to-back is OK
        int[][] intervals3 = {{0, 8}, {8, 10}, {10, 15}};
        System.out.println("Example 3 (back-to-back, no conflict):");
        System.out.println("  Output:   " + canAttendMeetings(intervals3));
        System.out.println("  Expected: true");

        System.out.println();

        // Example 4: touching then overlapping
        int[][] intervals4 = {{0, 8}, {8, 10}, {9, 15}};
        System.out.println("Example 4 (touching then overlapping):");
        System.out.println("  Output:   " + canAttendMeetings(intervals4));
        System.out.println("  Expected: false");

        System.out.println();

        // Example 5: single meeting — always true
        int[][] intervals5 = {{5, 10}};
        System.out.println("Example 5 (single meeting):");
        System.out.println("  Output:   " + canAttendMeetings(intervals5));
        System.out.println("  Expected: true");

        System.out.println();

        // Example 6: all duplicate meetings
        int[][] intervals6 = {{1, 5}, {1, 5}, {1, 5}};
        System.out.println("Example 6 (all duplicates):");
        System.out.println("  Output:   " + canAttendMeetings(intervals6));
        System.out.println("  Expected: false");
    }
}

