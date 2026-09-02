package org.example.amazon;

/**
 * You have n tasks. For each task i:
 * <p>
 * requiredTime[i] = how long the task actually needs to finish.
 * spentTime[i] = how long has already been spent on it so far.
 * So requiredTime[i] - spentTime[i] = the remaining gap — how much more time this task needs to be fully completed.
 * <p>
 * You also have a budget x of "extra time" you can spend across all tasks. You want to maximize the number of tasks you can fully complete, by choosing how to allocate your limited extra time budget.
 * <p>
 * Compute the remaining gap for every task: requiredTime[i] - spentTime[i].
 * Sort these gaps ascending — cheapest-to-finish tasks first.
 * Walk through the sorted gaps one at a time:
 * If gap <= 0, the task is already done (spent time already met or exceeded what was required) — it costs nothing extra, so it counts as completed for free. Bump count.
 * Else if your remaining budget x >= gap, you can afford to finish this task — spend gap from your budget, bump count.
 * Otherwise (budget x < gap), you can't afford this task. Since the list is sorted ascending, every task after this one costs at least as much — so there's no point continuing. Stop immediately (break).
 * Return the count of tasks completed.
 * <p>
 * Walkthrough matching the example: required = [4,3,7,2,5], spent = [1,3,4,0,3], x = 6
 * <p>
 * Remaining gaps: 4-1=3, 3-3=0, 7-4=3, 2-0=2, 5-3=2 → [3, 0, 3, 2, 2]
 * Sort ascending: [0, 2, 2, 3, 3]
 * <p>
 * Now walk with x = 6:
 * <p>
 * gap=0: already done (free) → count=1, x stays 6
 * gap=2: x(6) >= 2 → afford it → x = 6-2 = 4, count=2
 * gap=2: x(4) >= 2 → afford it → x = 4-2 = 2, count=3
 * gap=3: x(2) >= 3? No → can't afford → stop
 * <p>
 * Output: 3 tasks completed. Matches the screenshot's traced answer.
 *
 */

import java.util.*;

/*
 * TIME COMPLEXITY:  O(n log n) -- dominated by sorting the gaps array.
 *                    The single pass afterward is O(n).
 * SPACE COMPLEXITY: O(n) -- for the array of computed gaps.
 */
public class TaskAllocationMaxCompletions {

    /**
     * Returns the maximum number of tasks that can be fully completed
     * given the extra time budget x.
     */
    public int maxTasksCompleted(int[] requiredTime, int[] spentTime, int x) {
        int n = requiredTime.length;

        // ---- STEP 1: Compute each task's remaining gap ----
        // gap[i] = how much more time task i needs to be fully finished.
        // This can be zero or even negative if spentTime already meets
        // or exceeds requiredTime (already done, no extra cost needed).
        int[] remaining = new int[n];
        for (int i = 0; i < n; i++) {
            remaining[i] = requiredTime[i] - spentTime[i];
        }

        // ---- STEP 2: Sort the gaps ascending ----
        // We only care about the VALUES here (not which original task
        // index they belonged to), since we're just counting how many
        // tasks we can afford -- we don't need to report which ones.
        // A primitive int[] sort is used here for efficiency (no boxing
        // needed, unlike the previous problem where we needed to keep
        // track of original indices too).
        Arrays.sort(remaining);

        // Tracks how many tasks we've successfully completed so far.
        int count = 0;

        // Local mutable copy of the budget -- we'll spend it down as we
        // complete tasks. (Parameter x itself could be reused directly
        // in Java since primitives are passed by value, but naming it
        // budget here makes the spending logic clearer to read.)
        int budget = x;

        // ---- STEP 3: Walk the sorted gaps, cheapest first ----
        for (int gap : remaining) {

            if (gap <= 0) {
                // This task was already done before we even started --
                // spentTime already covered (or exceeded) requiredTime.
                // No budget needs to be spent; it's a free completion.
                count++;

            } else if (budget >= gap) {
                // We can afford to finish this task: spend exactly
                // `gap` amount of our budget on it.
                budget -= gap;
                count++;

            } else {
                // We can't afford this task's gap with what's left in
                // our budget. Because `remaining` is sorted ascending,
                // every task from here onward costs AT LEAST as much as
                // this one -- so none of them are affordable either.
                // No point scanning further; stop immediately.
                break;
            }
        }

        // ---- STEP 4: Return however many tasks got completed ----
        return count;
    }

    // ---- Simple manual test matching the walkthrough discussed earlier ----
    public static void main(String[] args) {
        TaskAllocationMaxCompletions solver = new TaskAllocationMaxCompletions();

        int[] required = {4, 3, 7, 2, 5};
        int[] spent = {1, 3, 4, 0, 3};
        int x = 6;

        // Expected trace:
        //   gaps = [3, 0, 3, 2, 2] -> sorted = [0, 2, 2, 3, 3]
        //   gap=0 -> free, count=1, budget=6
        //   gap=2 -> afford, count=2, budget=4
        //   gap=2 -> afford, count=3, budget=2
        //   gap=3 -> budget(2) < 3 -> stop
        // Expected output: 3
        System.out.println(solver.maxTasksCompleted(required, spent, x)); // 3
    }
}
