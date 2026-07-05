package org.example.snowflake;

import java.util.Arrays;
import java.util.Scanner;

public class Imp_MaxEventsAllOptions {

/*
1
Recursion tree depth:    up to n (one level per event considered)
Branching factor:        2 (skip or take) at every level

Number of leaf calls:    O(2^n)
Work per call (linear scan inside "take"): O(n)

Time:  O(n × 2^n)
Space: O(n)   ← recursion stack depth only (no memo table)


2 recursion with mnemoni
Distinct states:           (i, k) pairs → at most (n+1) × (k+1) = O(n × k)
Work per state (first time only):  O(log n)   ← binary search for nextIndex
Work per state (cache hit):        O(1)

Time:  O(n × k × log n)
Space: O(n × k)   ← memo table
       + O(n)     ← recursion stack depth (worst case, e.g. always "skip")


3 bottom up

recompute nextIndex[]:    O(n log n)         ← n binary searches, one per event
Fill the table:            O(n × k)           ← every cell is O(1) array access
                                                  (binary search already done)

Time:  O(n log n + n × k)
       which simplifies to O(n × k × log n) when compared apples-to-apples
       to the top-down version's per-cell cost, but technically the table
       fill itself is O(n×k) flat — the log n only appears in the
       precompute step, done once, not per cell
Space: O(n × k)   ← dp table
       + O(n)     ← nextIndex array
       + O(1)     ← no recursion stack at all



 */
    /**
     * BRUTE FORCE RECURSION (NO MEMOIZATION)
     * ---------------------------------------
     * Problem: Given n events [startDay, endDay, value], and a max count k of
     * events we may attend, pick at most k NON-OVERLAPPING events (where
     * "non-overlapping" means the next event's startDay must be STRICTLY
     * GREATER than the previous event's endDay) to maximize total value.
     * <p>
     * Approach:
     * At every event index i, we have exactly two choices:
     * 1. SKIP event i           -> move to i+1, k unchanged
     * 2. TAKE event i (if k>0)  -> add its value, jump to the next event
     * whose startDay > endDay_i, decrement k
     * <p>
     * We try BOTH choices and take the max. This is plain exhaustive search -
     * no caching of repeated subproblems, so the same (i, k) state can be
     * recomputed many times through different decision paths.
     * <p>
     * Time Complexity:  O(2^n) in the worst case (no pruning of repeated work)
     * - each event branches into skip/take
     * - "take" branch also does a linear scan to find the
     * next non-overlapping event, adding more work
     * Space Complexity: O(n) recursion stack depth in the worst case
     * <p>
     * This is intentionally inefficient - it exists to show WHY memoization
     * (the next version) is needed: the same (i, k) pair gets recomputed
     * over and over because multiple skip/take paths can land on the same
     * "next event index" with the same remaining k.
     */
    public class BruteForceRecursion {

        // events[i] = {startDay, endDay, value}
        static int[][] events;
        static int n;

        public static void main(String[] args) {
            Scanner sc = new Scanner(System.in);

            n = sc.nextInt();
            int k = sc.nextInt();

            events = new int[n][3];
            for (int i = 0; i < n; i++) {
                events[i][0] = sc.nextInt(); // startDay
                events[i][1] = sc.nextInt(); // endDay
                events[i][2] = sc.nextInt(); // value
            }

            // Sort events by startDay so that scanning forward for the
            // "next non-overlapping event" makes sense (events later in
            // the array always start on or after events earlier in the array).
            Arrays.sort(events, (a, b) -> Integer.compare(a[0], b[0]));

            int result = solve(0, k);

            System.out.println(result);
        }

        /**
         * solve(i, k) = max total value achievable using events from index i
         * onward (inclusive), attending at most k of them.
         * <p>
         * Base case: if we've run out of events (i == n) OR we've used up our
         * k attendances (k == 0), no more value can be added -> return 0.
         */
        static int solve(int i, int k) {
            // ---- BASE CASE ----
            if (i == n || k == 0) {
                return 0;
            }

            // ---- CHOICE 1: SKIP event i ----
            // We simply move on to the next event without spending an
            // attendance slot or gaining value.
            int skip = solve(i + 1, k);

            // ---- CHOICE 2: TAKE event i ----
            // We must find the next event (call it index j) whose startDay
            // is strictly greater than events[i]'s endDay - that is the
            // earliest event we are allowed to attend AFTER this one.
            //
            // Brute force version: do this with a plain linear scan.
            // (We will replace this with binary search in the optimized
            // bottom-up version later, since events are sorted by startDay.)
            int nextIndex = i + 1;
            while (nextIndex < n && events[nextIndex][0] <= events[i][1]) {
                nextIndex++;
            }

            // Taking event i: add its value, recurse from nextIndex with one
            // fewer attendance remaining (k - 1).
            int take = events[i][2] + solve(nextIndex, k - 1);

            // ---- COMBINE ----
            // The optimal answer at this state is whichever choice (skip or
            // take) yields more total value.
            return Math.max(skip, take);
        }
    }


    /**
     * TOP-DOWN DP WITH MEMOIZATION
     * ------------------------------
     * Same recursive structure as the brute force version, but we observe
     * that solve(i, k) is called repeatedly with the SAME (i, k) pair via
     * different decision paths (e.g. skip->skip->take and take->skip can
     * both land on the same next index with the same remaining k).
     * <p>
     * These are "overlapping subproblems" - the classic signal to memoize:
     * cache the result of solve(i, k) the first time we compute it, and
     * simply return the cached value on every subsequent call with the
     * same (i, k).
     * <p>
     * We also replace the brute force's linear scan (to find the next
     * non-overlapping event) with BINARY SEARCH, since events[] is sorted
     * by startDay. This turns an O(n) scan into an O(log n) lookup.
     * <p>
     * Time Complexity:  O(n * k * log n)
     * - O(n * k) distinct (i, k) states
     * - O(log n) work per state (binary search), since
     * each state is computed only ONCE thanks to memo
     * Space Complexity: O(n * k) for the memo table + O(n) recursion depth
     * <p>
     * The constraint given in the problem (1 <= k * n <= 1e6) is a direct
     * hint that an O(n * k * log n) solution is exactly what's intended.
     */
    public class TopDownMemoization {

        static int[][] events;
        static int n;

        // memo[i][k] = cached answer for solve(i, k); -1 means "not computed yet"
        static int[][] memo;

        public static void main(String[] args) {
            Scanner sc = new Scanner(System.in);

            n = sc.nextInt();
            int k = sc.nextInt();

            events = new int[n][3];
            for (int i = 0; i < n; i++) {
                events[i][0] = sc.nextInt(); // startDay
                events[i][1] = sc.nextInt(); // endDay
                events[i][2] = sc.nextInt(); // value
            }

            // Sort by startDay - required both for correctness of the
            // "next non-overlapping event" logic AND for binary search to work.
            Arrays.sort(events, (a, b) -> Integer.compare(a[0], b[0]));

            // memo table sized [n+1][k+1] so that index i == n (base case
            // "no events left") and k == 0 (base case "no attendances left")
            // are valid indices too.
            memo = new int[n + 1][k + 1];
            for (int[] row : memo) {
                Arrays.fill(row, -1); // -1 = "not yet computed" sentinel
            }

            int result = solve(0, k);

            System.out.println(result);
        }

        /**
         * solve(i, k) = max total value achievable using events from index i
         * onward, attending at most k of them.
         * <p>
         * Identical logic to brute force, but:
         * (a) checks the memo table before doing any work
         * (b) stores the result in the memo table before returning
         * (c) uses binary search instead of linear scan to find next index
         */
        static int solve(int i, int k) {
            // ---- BASE CASE ----
            if (i == n || k == 0) {
                return 0;
            }

            // ---- MEMO CHECK ----
            // If we've already solved this exact (i, k) state before,
            // return the cached answer immediately instead of recomputing.
            if (memo[i][k] != -1) {
                return memo[i][k];
            }

            // ---- CHOICE 1: SKIP event i ----
            int skip = solve(i + 1, k);

            // ---- CHOICE 2: TAKE event i ----
            // Binary search for the first index j such that
            // events[j].startDay > events[i].endDay.
            // This is an "upper bound" search over the startDay values.
            int nextIndex = findNextIndex(i);

            int take = events[i][2] + solve(nextIndex, k - 1);

            // ---- COMBINE + CACHE ----
            int best = Math.max(skip, take);
            memo[i][k] = best; // cache before returning so future calls reuse it
            return best;
        }

        /**
         * Binary search for the first index j (j > i) such that
         * events[j][0] (startDay) > events[i][1] (endDay of event i).
         * <p>
         * This is exactly "upper_bound" on startDay values relative to the
         * target endDay. Search range is [i+1, n-1] since the next event we
         * could possibly take must come after index i in the sorted array.
         * <p>
         * Returns n if no such event exists (meaning event i was the last
         * possible event to attend).
         */
        static int findNextIndex(int i) {
            int targetEndDay = events[i][1];
            int lo = i + 1;
            int hi = n; // exclusive upper bound; n means "not found"

            while (lo < hi) {
                int mid = lo + (hi - lo) / 2;
                if (events[mid][0] > targetEndDay) {
                    // events[mid] is a VALID candidate (starts after target ends),
                    // but there might be an even earlier valid index to the left.
                    hi = mid;
                } else {
                    // events[mid] still overlaps (or touches) - must search further right.
                    lo = mid + 1;
                }
            }
            // lo == hi == first index where startDay > targetEndDay (or n if none)
            return lo;
        }
    }



    public class AttendEventDPWIthoutRecursion {

        /**
         * Binary search helper.
         * Finds how many events (in endDays[0..limit-1]) end STRICTLY before targetStart.
         * Returns count of such events — this becomes our "compatible" index into dp.
         *
         * Example: endDays=[2,5,5,6], limit=3, targetStart=3
         *   endDays[0]=2 < 3 → yes
         *   endDays[1]=5 < 3 → no
         *   result = 1 (only 1 event ends before start=3)
         *
         *
         * i=0  → base case, no events considered, all zeros
         * i=1  → now consider event[0]
         * i=2  → now consider event[0] and event[1]
         * i=3  → now consider event[0], event[1], event[2]
         * i=4  → now consider all 4 events
         *
         * dp[i][j] means:
         * best value you can get
         * considering the first i events
         * attending at most j of them
         *
         * dp[1][1]
         * i=1 → considering first 1 event only (event[0])  // i=1 dont mean event 1,
         * it mean consider only first event which is event0
         * j=1 → allowed to attend at most 1 event
         *
         *
         *
         *dp[1][2]
         * i=1 → considering first 1 event only (event[0])
         * j=2 → allowed to attend at most 2 events
         * "What is the best value I can get if I only know about event[0] and can attend at most 2 events?"
         * Notice — even though budget is 2, only 1 event exists in consideration. So answer is same as dp[1][1].
         *
         *
         * dp[3][2]
         * i=3 → considering first 3 events (event[0], event[1], event[2])
         * j=2 → allowed to attend at most 2 events
         * "What is the best value I can get from the first 3 events, attending at most 2?"

         * events after sorting by end day:
         * index  start  end  value
         *   0      1     2     4
         *   1      1     5     3
         *   2      3     5     6
         *   3      4     6     5

         *
         * dp filled up
         *      j=0  j=1  j=2
         * i=0   0    0    0
         * i=1   0    4    4
         * i=2   0    4    4
         * i=3   0    6   10
         * i=4   0    6   10
         *
         *
         *
         */
        private static int binarySearchFloor(int[] endDays, int limit, int targetStart) {
            int lo = 0, hi = limit - 1, result = 0;
            while (lo <= hi) {
                int mid = lo + (hi - lo) / 2;
                if (endDays[mid] < targetStart) {
                    result = mid + 1;  // mid qualifies, try right half for more
                    lo = mid + 1;
                } else {
                    hi = mid - 1;      // mid does not qualify, try left half
                }
            }
            return result;
        }

        public static int SolveAttendEventDPWithoutRecursion(int[][] events, int k) {

            int n = events.length;

            // ── Step 1: Sort events by end day ──────────────────────────────────
            // Why end day? Because when we process event i, we need to know
            // which PREVIOUS events are compatible (end before i starts).
            // Sorting by end day ensures endDays[] is also sorted, which is
            // required for binary search to work correctly.
            //
            // Before sort:         After sort (by end day):
            // [1,2,4]              [1,2,4]  → event[0], ends day 2
            // [3,5,6]              [1,5,3]  → event[1], ends day 5
            // [1,5,3]              [3,5,6]  → event[2], ends day 5
            // [4,6,5]              [4,6,5]  → event[3], ends day 6
            Arrays.sort(events, (a, b) -> a[1] - b[1]);

            // ── Step 2: Extract end days into separate array ─────────────────────
            // We binary search this array to find compatible events.
            // endDays[i] = end day of event[i] after sorting.
            //
            // endDays = [2, 5, 5, 6]
            //            ↑  ↑  ↑  ↑
            //           e0 e1 e2 e3
            int[] endDays = new int[n];
            for (int i = 0; i < n; i++) {
                endDays[i] = events[i][1];
            }

            // ── Step 3: Initialize DP table ─────────────────────────────────────
            // dp[i][j] = best value considering first i events, attending at most j
            //
            // Size: (n+1) x (k+1)
            //   → n+1 rows because i is 1-indexed (i=0 means no events considered)
            //   → k+1 cols because j is 1-indexed (j=0 means zero budget)
            //
            // Java initializes int arrays to 0, which handles both base cases:
            //   dp[0][j] = 0 for all j → no events considered, value is 0
            //   dp[i][0] = 0 for all i → budget is 0, can attend nothing, value is 0
            //
            // Initial table (n=4, k=2):
            //      j=0  j=1  j=2
            // i=0   0    0    0    ← base case: no events
            // i=1   0    ?    ?
            // i=2   0    ?    ?
            // i=3   0    ?    ?
            // i=4   0    ?    ?
            int[][] dp = new int[n + 1][k + 1];

            // ── Step 4: Fill DP table row by row ────────────────────────────────
            // Outer loop: i goes from 1 to n (1-indexed)
            //   i=1 means we are considering event[0] (0-indexed)
            //   i=2 means we are considering event[0] and event[1]
            //   and so on...
            //
            // Inner loop: j goes from 1 to k
            //   j=0 column is already 0 (base case), so we start from j=1
            //
            // For each cell dp[i][j] we make two choices:
            //   SKIP  → don't attend event i, best value stays dp[i-1][j]
            //   ATTEND → attend event i, add its value to best compatible events
            for (int i = 1; i <= n; i++) {

                // Convert 1-indexed i to 0-indexed event array access
                // i=1 → events[0], i=2 → events[1], etc.
                int start = events[i - 1][0];
                int value = events[i - 1][2];

                // Binary search: how many event end date less then current event start date
                // These are the ONLY events safe to pair with current event.
                //
                // We search endDays[0..i-2] because:
                //   → endDays[0..i-1] are the first i events
                //   → we exclude current event itself (index i-1)
                //   → so we search [0..i-2] which is limit=i-1
                int compatible = binarySearchFloor(endDays, i - 1, start);

                // compatible tells us:
                //   dp[compatible][j-1] = best value from events that
                //   safely precede current event, using j-1 budget
                for (int j = 1; j <= k; j++) {

                    // ── CHOICE 1: SKIP event i ───────────────────────────────
                    // We don't attend event i.
                    // Best value is same as without considering event i at all.
                    // That is dp[i-1][j] — same budget, one fewer event considered.
                    //
                    // Example at i=3 (event[2]=[3,5,6]), j=1:
                    //   skip = dp[2][1] = 4
                    //   meaning: best value from event[0],event[1] with budget 1 = 4
                    int skip = dp[i - 1][j];

                    // ── CHOICE 2: ATTEND event i ─────────────────────────────
                    // We attend event i.
                    // We need best value from compatible events using j-1 budget,
                    // then add value of current event.
                    //
                    // dp[compatible][j-1]:
                    //   compatible = how many events end before current starts
                    //   j-1 = one slot used for current event
                    //
                    // Example at i=3 (event[2]=[3,5,6]), j=2:
                    //   compatible = 1 (only event[0] ends before day 3)
                    //   attend = dp[1][1] + 6
                    //          = 4 + 6 = 10
                    //   meaning: attend event[0] (value 4) + event[2] (value 6)
                    int attend = dp[compatible][j - 1] + value;

                    // Take the better of skip or attend
                    dp[i][j] = Math.max(skip, attend);
                }
            }

            // ── Step 5: Return answer ────────────────────────────────────────────
            // dp[n][k] = best value from ALL n events with FULL budget k
            return dp[n][k];
        }

        public static void main(String[] args) {

            // Test case:
            // events = [[1,2,4],[3,5,6],[1,5,3],[4,6,5]], k=2
            // Expected output: 10 (attend event[0] value=4 + event[2] value=6)
            //
            // DP table after filling:
            //      j=0  j=1  j=2
            // i=0   0    0    0
            // i=1   0    4    4   ← event[0]=[1,2,4], attend alone = 4
            // i=2   0    4    4   ← event[1]=[1,5,3], overlaps event[0], skip
            // i=3   0    6   10   ← event[2]=[3,5,6], pairs with event[0] = 10
            // i=4   0    6   10   ← event[3]=[4,6,5], can't beat 10, skip
            int[][] events = {{1, 2, 4}, {3, 5, 6}, {1, 5, 3}, {4, 6, 5}};
            int k = 2;
            System.out.println(SolveAttendEventDPWithoutRecursion(events, k)); // prints 10
        }
    }





}
