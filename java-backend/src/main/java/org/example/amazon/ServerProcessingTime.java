package org.example.amazon;

/**
 * The problem, in plain terms:
 * <p>
 * You have an array of response times. Repeat the following until no elements remain "active":
 * <p>
 * Among all still-active elements, find the one with the minimum value.
 * Add its value to a running total.
 * Remove it, and also remove its immediate active neighbors (the nearest still-active element to
 * its left, and the nearest still-active element to its right) — but note: the neighbors
 * themselves are removed without their value being added to the total. Only the selected
 * minimum's value gets added each round.
 * <p>
 * <p>
 * Example
 * responseTimes = [4, 2, 9, 1, 7, 3]
 * index           0  1  2  3  4  5
 * <p>
 * Initially everything is active:
 * [4, 2, 9, 1, 7, 3]
 * Step 1: minimum = 1 at index 3
 * Select 1.
 * <p>
 * Its active neighbors are:
 * index 2 → 9
 * index 4 → 7
 * Remove them:
 * [4, 2, X, 1, X, 3]
 * ↑
 * selected
 * Total:1
 * <p>
 * Step 2: minimum active = 2 at index 1
 * Current active elements:
 * 4, 2, 3
 * <p>
 * For index 1:
 * nearest active left = 4 at index 0
 * nearest active right = 3 at index 5
 * <p>
 * So we remove both:
 * [X, 2, X, 1, X, X]
 * ↑
 * selected
 * <p>
 * Total: 1 + 2 = 3
 * <p>
 * Now nothing is active.
 * Answer: 3
 *
 */

import java.util.*;

public class ServerProcessingTime {


    /**
     * SERVER REQUEST THROTTLING (MIN SUM SELECTION)
     * ================================================================
     *
     *   Step 1: Sort all indices [0..n-1] by their responseTimes value,
     *           ascending. This tells us the exact order elements would be
     *           picked in, IF they haven't already been removed by the time
     *           their turn comes up.
     *
     *   Step 2: Walk through that sorted order. For each index:
     *             - If it's already been removed (marked earlier as someone
     *               else's neighbor), skip it entirely -- it never gets to
     *               be "the selected minimum."
     *             - Otherwise, this index IS being selected as this round's
     *               minimum. Add its value to the total.
     *             - Find its nearest still-active neighbor to the left, and
     *               nearest still-active neighbor to the right (skipping
     *               past anything already removed in each direction).
     *             - Mark this index AND both of those found neighbors as
     *               removed.
     *
     *   Step 3: Once we've walked the entire sorted order, return the total
     *
     * TIME COMPLEXITY:  O(n log n) -- dominated by the initial sort; the
     *                    main pass and all neighbor searches combined are O(n).
     * SPACE COMPLEXITY: O(n) -- for the sorted index array and the "removed"
     *                    tracking set.
     */


    /**
     * Simulates the repeated "select minimum, remove it and its active
     * neighbors" process, and returns the sum of all selected minimums.
     */
    public int totalResponseTime(int[] responseTimes) {
        int n = responseTimes.length;

        // ---- STEP 1: Sort indices (not values!) by their value ----
        // We need to know, for each index, what its response time is
        // AND what position it holds in the array (to search left/right
        // neighbors later) -- so we sort the indices themselves rather
        // than sorting a copy of the values array, which would lose the
        // original position information.
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) {
            order[i] = i;
        }
        // Sort ascending by the VALUE each index points to.
        Arrays.sort(order, (a, b) -> responseTimes[a] - responseTimes[b]);

        // Tracks which indices have already been removed (either as a
        // selected minimum, or as someone else's removed neighbor).
        // Using a boolean array instead of a Set here for O(1) direct
        // lookups without hashing overhead.
        boolean[] removed = new boolean[n];

        // Running total of all values that were ever selected as "this
        // round's minimum."
        int total = 0;

        // ---- STEP 2: Walk the sorted order, simulating each round ----
        for (int idx : order) {

            // If this index was already removed earlier (as some other
            // round's neighbor), it never gets its own turn -- skip it.
            if (removed[idx]) {
                continue;
            }

            // This index has NOT been removed yet, and since we're
            // walking in ascending value order, it is guaranteed to be
            // the smallest VALUE among all currently-active elements.
            // (Anything smaller than it would have appeared earlier in
            // "order" and would have already claimed its turn or
            // removed this index as a neighbor by now.)
            // So this index is officially "selected" this round.
            total += responseTimes[idx];

            // ---- Find the nearest still-ACTIVE neighbor to the left ----
            // Start immediately to the left of idx, and keep stepping
            // further left as long as we're in bounds AND the position
            // we're looking at has already been removed (we need the
            // nearest one that's still ACTIVE, so we skip past dead ones).
            int left = idx - 1;
            while (left >= 0 && removed[left]) {
                left--;
            }

            // ---- Find the nearest still-ACTIVE neighbor to the right ----
            // Same idea, mirrored: step right until we're out of bounds
            // or land on a still-active position.
            int right = idx + 1;
            while (right < n && removed[right]) {
                right++;
            }

            // Mark the found left neighbor (if any) as removed. Its
            // value is NOT added to total -- only the selected index's
            // value gets counted.
            if (left >= 0) {
                removed[left] = true;
            }

            // Mark the found right neighbor (if any) as removed, same
            // reasoning -- its value is discarded, not summed.
            if (right < n) {
                removed[right] = true;
            }

            // Finally, mark the selected index itself as removed too,
            // so it's never revisited or re-selected in a later round
            // (it shouldn't be, since we're walking each index exactly
            // once in "order", but this also protects correctness if
            // this index happens to be re-encountered via some edge case).
            removed[idx] = true;
        }

        // ---- STEP 3: All rounds simulated -- return the accumulated sum ----
        return total;
    }

    // ---- Simple manual test matching the walkthrough discussed earlier ----
    public static void main(String[] args) {
        ServerProcessingTime solver = new ServerProcessingTime();

        int[] responseTimes = {4, 2, 9, 1, 7, 3};

        // Expected trace:
        //   Round 1: min=1 (idx3) -> total=1, remove idx2(9), idx3(1), idx4(7)
        //   Round 2: min=2 (idx1) -> total=3, remove idx0(4), idx1(2)
        //   Round 3: min=3 (idx5) -> total=6, remove idx5(3)
        // Expected total = 6
        System.out.println(solver.totalResponseTime(responseTimes)); // 6
    }
}
