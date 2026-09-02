package org.example.servicenow;

import java.util.*;

public class mergedInterval {

    public static int[][] merge(int[][] intervals) {

        // Edge case: no intervals.
        if (intervals == null || intervals.length == 0) {
            return new int[0][0];
        }

        /*
         * Step 1: Sort intervals by their START time.
         *
         * Example:
         *
         * [[8,10], [1,3], [2,6], [15,18]]
         *
         * becomes:
         *
         * [[1,3], [2,6], [8,10], [15,18]]
         *
         * Sorting is important because once intervals are
         * ordered by start time, we only need to compare the
         * current interval with the last merged interval.
         */
        Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));


        /*
         * We use a List because we don't know beforehand
         * how many intervals will remain after merging.
         *
         * For example:
         *
         * 5 intervals might become only 2 intervals.
         */
        List<int[]> merged = new ArrayList<>();


        /*
         * Start with the first interval.
         */
        merged.add(intervals[0]);


        /*
         * Step 2: Process every remaining interval.
         */
        for (int i = 1; i < intervals.length; i++) {

            int currentStart = intervals[i][0];
            int currentEnd = intervals[i][1];


            /*
             * Get the last interval that we have already
             * put into the merged list.
             *
             * This is the only interval we need to compare
             * against.
             */
            int[] lastMerged = merged.get(merged.size() - 1);

            int lastStart = lastMerged[0];
            int lastEnd = lastMerged[1];


            /*
             * Step 3: Check for overlap.
             *
             * Example:
             *
             * last interval:     [1, 5]
             * current interval:  [3, 8]
             *
             * currentStart = 3
             * lastEnd      = 5
             *
             * Since:
             *
             *     3 <= 5
             *
             * the intervals overlap.
             */
            if (currentStart <= lastEnd) {

                /*
                 * Step 4: Merge the intervals.
                 *
                 * Start remains the same because intervals
                 * are sorted by start time.
                 *
                 * For the end, take the larger of the two.
                 *
                 * Example:
                 *
                 * [1,5] + [3,8]
                 *
                 * becomes:
                 *
                 * [1,8]
                 */
                lastMerged[1] = Math.max(lastEnd, currentEnd);

            } else {

                /*
                 * No overlap.
                 *
                 * Example:
                 *
                 * last interval:    [1,5]
                 * current interval: [8,10]
                 *
                 * Since:
                 *
                 *     8 > 5
                 *
                 * there is a gap.
                 *
                 * Therefore, current interval becomes
                 * a separate merged interval.
                 */
                merged.add(new int[]{currentStart, currentEnd});
            }
        }


        /*
         * Convert the List<int[]> back into int[][].
         */
        return merged.toArray(new int[merged.size()][]);
    }


    public static void main(String[] args) {

        int[][] intervals = {
                {1, 3},
                {2, 6},
                {8, 10},
                {15, 18}
        };

        int[][] result = merge(intervals);


        // Print the result.
        System.out.println("Merged intervals:");

        for (int[] interval : result) {
            System.out.println(
                    "[" + interval[0] + ", " + interval[1] + "]"
            );
        }
    }
}
