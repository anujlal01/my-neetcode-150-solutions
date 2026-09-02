package org.example.intervals;

/*
Given an array of meeting time intervals consisting of start and end times [[s1,e1],[s2,e2],...] (si < ei), find the minimum number of conference rooms required.)

(0,8),(8,10) is not conflict at 8

Example 1

Input: intervals = [(0,30),(5,10),(15,20)]
Output: 2
Explanation:
We need two meeting rooms
room1: (0,30)
room2: (5,10),(15,20)
Example2

Input: intervals = [(2,7)]
Output: 1
Explanation:
Only need one meeting room

 */

import java.util.Arrays;

public class MeetingOverlap2 {
    /*
    You have meetings with start/end times and
    need to find the minimum number of rooms required so all meetings can run simultaneously
    without conflict.T

    he key insight:
    the number of rooms needed at any moment = the number of meetings currently in progress.
    You need to track the peak of that count.

    The Algorithm (Two Pointer)
     1. The elegant approach uses two sorted arrays — one for start times,
     one for end times — and two pointers walking through them simultaneously.
     Think of it like a room check-in/check-out counter:
     2. When a meeting starts → someone checks in (need a room)
     3. When a meeting ends → someone checks out (room freed)
     4. rack peak simultaneous occupancy

     Steps:
     1. Separate and sort start times and end times independently into two arrays
     2. Initialize two pointers — s = 0 pointing into starts, e = 0 pointing into ends —
     and set rooms = 0, maxRooms = 0
     3. Loop while s < n — keep going until every meeting start has been processed:
     4. If starts[s] < ends[e] → new meeting starts before any room frees up →
     need a new room → rooms++, s++
     5. If starts[s] >= ends[e] → a meeting has ended, room is free →
     reuse that room → rooms--, e++ (s does NOT move — the same meeting still needs a room,
     so we check again with the next end)
     6. After each decision, update maxRooms = max(maxRooms, rooms)
     Return maxRooms — the peak number of simultaneous rooms ever needed



     Full Trace —
starts = [0,  5, 15]   n=3
ends   = [10, 20, 30]
Step    s   e  starts[s]    ends[e]     starts[s] < ends[e]?        Action          rooms
1       0   0   0            10         0 < 10 ✅                new room, s→1       1
2       1   0   5            10         5 < 10 ✅                new room, s→2       2
3       2   0   15           10         15 < 10 ❌               free room, e→1      1
4       2   1   15           20         15 < 20 ✅               new room, s→3       2
—       3   ——  —            -          s == n → STOP               ——               -

     */


    public static int minMeetingRooms(int[][] intervals) {
        if (intervals.length == 0) return 0;

        int n = intervals.length;

        // Step 1: Separate into start and end arrays and sort independently
        int[] starts = new int[n];
        int[] ends = new int[n];

        for (int i = 0; i < n; i++) {
            starts[i] = intervals[i][0];
            ends[i] = intervals[i][1];
        }

        Arrays.sort(starts);
        Arrays.sort(ends);

        // Step 2: Two pointers
        int rooms = 0;
        int maxRooms = 0;
        int s = 0, e = 0;

        while (s < n) {
            if (starts[s] < ends[e]) {
                // New meeting starts before any meeting ends → need a new room
                rooms++;
                s++;
            } else {
                // A room freed up (start >= end, touching is NOT a conflict)
                rooms--;
                e++;
            }
            //rooms goes up and down throughout the loop — it's a live counter, not a peak tracker.
            //At the end of the loop, rooms reflects the number of rooms in use at the last moment —
            // which could be less than the peak.
            maxRooms = Math.max(maxRooms, rooms);
        }

        return maxRooms;
    }

    public static void main(String[] args) {

        // Example 1: needs 2 rooms
        int[][] intervals1 = {{0, 30}, {5, 10}, {15, 20}};
        System.out.println("Example 1:");
        System.out.println("  Output:   " + minMeetingRooms(intervals1));
        System.out.println("  Expected: 2");

        System.out.println();

        // Example 2: only one meeting
        int[][] intervals2 = {{2, 7}};
        System.out.println("Example 2 (single meeting):");
        System.out.println("  Output:   " + minMeetingRooms(intervals2));
        System.out.println("  Expected: 1");

        System.out.println();

        // Example 3: back-to-back meetings share a room
        int[][] intervals3 = {{0, 8}, {8, 10}, {10, 15}};
        System.out.println("Example 3 (back-to-back, 1 room):");
        System.out.println("  Output:   " + minMeetingRooms(intervals3));
        System.out.println("  Expected: 1");

        System.out.println();

        // Example 4: all meetings overlap — need 3 rooms
        int[][] intervals4 = {{0, 8}, {2, 6}, {5, 9}};
        System.out.println("Example 4 (all overlap, 3 rooms):");
        System.out.println("  Output:   " + minMeetingRooms(intervals4));
        System.out.println("  Expected: 3");

        System.out.println();

        // Example 5: no overlaps at all
        int[][] intervals5 = {{1, 3}, {4, 6}, {7, 9}};
        System.out.println("Example 5 (no overlaps, 1 room):");
        System.out.println("  Output:   " + minMeetingRooms(intervals5));
        System.out.println("  Expected: 1");

        System.out.println();

        // Example 6: all same time — need as many rooms as meetings
        int[][] intervals6 = {{1, 5}, {1, 5}, {1, 5}};
        System.out.println("Example 6 (all identical, 3 rooms):");
        System.out.println("  Output:   " + minMeetingRooms(intervals6));
        System.out.println("  Expected: 3");
    }
}

