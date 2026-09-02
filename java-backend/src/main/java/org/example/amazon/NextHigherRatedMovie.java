package org.example.amazon;
/*
You're given a list of movie ratings, in order. For each movie,
find the index of the next movie to its right that has a strictly higher rating.
If no such movie exists, output -1 for that position.

fo rexample
ratings = [3, 1, 4, 2, 5]:
result = [2, 2, 4, 4, -1]

Algo
Brute force would be: for each movie, scan rightward until you find something bigger → O(n²).
The stack trick gets this to O(n) by being clever about when we resolve an answer.

The stack holds indices of movies that are still "waiting" for their next-higher movie — and the stack is kept in decreasing rating order from bottom to top (that's the "monotonic" part: ratings only ever decrease as you go up the stack). Here's the intuition:

1. We walk left to right. For each new movie i, ask: "does this new rating resolve anyone waiting
on the stack?"
2. If the top of the stack has a smaller rating than the current movie,
that waiting movie has finally found its answer — the current movie i is its "next higher."
3. Pop it, record the answer, and check the new top (there could be a chain —
4. multiple older movies were all waiting for something like this).
5. Once the stack top's rating is ≥ current rating (or stack is empty), stop popping —
push the current movie's index, since it's now also waiting.
6 At the end, anything left on the stack never found a next-higher movie → stays -1.


Walkthrough with ratings = [3, 1, 4, 2, 5]:

i	rating	stack before	action	stack after	result so far
0	3	[]	nothing to pop (empty) → push 0	[0]	[-1,-1,-1,-1,-1]
1	1	[0]	ratings[0]=3, not < 1 → don't pop → push 1	[0,1]	[-1,-1,-1,-1,-1]
2	4	[0,1]	ratings[1]=1 < 4 → pop 1, result[1]=2; ratings[0]=3 < 4 → pop 0, result[0]=2; stack empty → push 2	[2]	[2,2,-1,-1,-1]
3	2	[2]	ratings[2]=4, not < 2 → don't pop → push 3	[2,3]	[2,2,-1,-1,-1]
4	5	[2,3]	ratings[3]=2 < 5 → pop 3, result[3]=4; ratings[2]=4 < 5 → pop 2, result[2]=4; stack empty → push 4	[4]	[2,2,4,4,-1]

End of loop. Stack still has [4] (movie index 4, rating 5) — nothing ever beats it, so its result stays -1.

Final: result = [2, 2, 4, 4, -1]


 */
import java.util.*;

/**
 * NEXT HIGHER RATED MOVIE  (Next Greater Element pattern -- see LC 496 / 503 / 739)
 * ====================================================================================
 *
 * THE PROBLEM (in plain English):
 * We have a list of movie ratings, in order. For each movie, we want to
 * know the INDEX of the next movie to its right that has a STRICTLY
 * higher rating. If no such movie exists further to the right, the
 * answer for that movie is -1.
 *
 * THE ALGORITHM (in plain English) -- "monotonic stack":
 * A brute-force approach would be: for every movie, scan everything to
 * its right until we find a bigger rating. That's O(n^2) in the worst
 * case (e.g. strictly decreasing ratings, where every movie has to scan
 * almost the whole rest of the list).
 *
 * Instead, we keep a STACK of movie indices that are still "waiting" to
 * find their next-higher movie. The key property we maintain: as long as
 * a movie's index is sitting on the stack, its rating is higher than
 * everything below it on the stack (so the stack's ratings, read from
 * bottom to top, are always in DECREASING order -- that's what makes it
 * "monotonic").
 *
 * We walk left to right, one movie at a time. For each new movie:
 *   - Check the movie waiting at the TOP of the stack. If that waiting
 *     movie's rating is LOWER than our current movie's rating, we just
 *     found its answer! Our current movie is the "next higher" it's been
 *     waiting for. Pop it off, record the answer, and check the new top
 *     -- there might be a whole chain of movies all waiting for exactly
 *     this kind of jump upward, so we keep popping until the top of the
 *     stack is no longer lower than us (or the stack is empty).
 *   - Once nothing more can be resolved, push OUR OWN index onto the
 *     stack -- we're now waiting too, for some future movie taller than us.
 *
 * At the very end, whatever indices are still sitting on the stack never
 * found a next-higher movie, so their answers remain -1 (the initial
 * default we filled the result array with).
 *
 * WHY THIS IS O(n) DESPITE THE NESTED WHILE LOOP:
 * It looks like a loop inside a loop, but each index is pushed onto the
 * stack exactly ONCE and popped off AT MOST once, ever. So across the
 * entire run, the total number of push/pop operations is bounded by 2n,
 * not n^2. This "amortized" analysis is a common thing to point out in
 * interviews when discussing monotonic stack solutions.
 *
 * TIME COMPLEXITY:  O(n) -- each index pushed once, popped at most once.
 * SPACE COMPLEXITY: O(n) -- the stack, in the worst case, could hold
 *                    every index (e.g. strictly decreasing ratings).
 */
public class NextHigherRatedMovie {

    /**
     * LEFT-TO-RIGHT VERSION.
     *
     * Walks the ratings array left to right, using a stack of indices
     * that are still waiting to be resolved. Resolves PAST entries
     * retroactively whenever we encounter something taller.
     */
    public int[] nextHigherRating(int[] ratings) {
        int n = ratings.length;

        // result[i] will hold the index of the next strictly-higher-rated
        // movie to the right of movie i. Default every entry to -1,
        // meaning "no higher movie found" -- this stays true for any
        // index we never manage to resolve during the scan.
        int[] result = new int[n];
        Arrays.fill(result, -1);

        // The stack holds INDICES (not ratings) of movies that are still
        // "waiting" for a taller movie to come along. Invariant: reading
        // the stack from bottom to top, ratings[stack[bottom]] > ratings[stack[bottom+1]]
        // > ... i.e. it's always monotonically decreasing top-to-bottom...
        // actually bottom-to-top decreasing, meaning the smallest waiting
        // rating is always on TOP (easiest to resolve next).
        Deque<Integer> stack = new ArrayDeque<>();

        // Walk every movie left to right exactly once.
        for (int i = 0; i < n; i++) {

            // Keep resolving waiting movies as long as:
            //   (a) there IS a movie waiting on the stack, AND
            //   (b) that waiting movie's rating is LOWER than our
            //       current movie's rating (meaning we're the "next
            //       higher" movie it's been waiting for).
            while (!stack.isEmpty() && ratings[stack.peek()] < ratings[i]) {

                // Pop the resolved index off the stack -- it's done
                // waiting, we just found its answer.
                int waitingIdx = stack.pop();

                // Record that movie i is the next-higher movie for
                // waitingIdx.
                result[waitingIdx] = i;

                // Loop continues: maybe the NEW top of the stack is
                // also lower than ratings[i] and gets resolved too
                // (a whole chain of movies can all share the same
                // "next higher" answer).
            }

            // Whether or not we resolved anyone, movie i itself is now
            // unresolved and must wait for its OWN next-higher movie
            // (which might be movie i+1, or much later, or never).
            // Push its index onto the stack.
            stack.push(i);
        }

        // Anything still left on the stack when the loop ends never
        // found a taller movie to its right -- those entries in result
        // correctly remain -1 (never touched after the initial fill).
        return result;
    }

    /**
     * RIGHT-TO-LEFT VERSION (equivalent result, different mechanics).
     *
     * Instead of resolving PAST entries retroactively, this version
     * resolves the CURRENT entry immediately, by keeping a stack of
     * candidate "next higher" values as we walk backward from the end.
     *
     * Key difference in the stack's contents/meaning: here, whatever is
     * left on the stack after popping is DIRECTLY the answer for the
     * current index (not something we resolve later) -- because we're
     * walking from the right, anything remaining on the stack is
     * guaranteed to be the nearest higher-or-equal-ranked... actually
     * strictly higher-ranked movie to our right that could still be our
     * answer.
     */
    public int[] nextHigherRight(int[] ratings) {
        int n = ratings.length;

        int[] result = new int[n];
        Arrays.fill(result, -1);

        // Stack of indices representing "candidates" that could be the
        // answer for movies further to the left. Maintained so that,
        // read from top to bottom, ratings are increasing -- the TOP of
        // the stack is always the CLOSEST (smallest-index-distance)
        // strictly-higher candidate found so far.
        Deque<Integer> stack = new ArrayDeque<>();

        // Walk from the last movie down to the first.
        for (int i = n - 1; i >= 0; i--) {

            // Before considering movie i as a candidate for movies to
            // ITS left, first clean out anything on the stack that is
            // NOT strictly higher than ratings[i] -- those entries can
            // never be anyone's "next higher" answer once movie i exists,
            // because movie i is closer AND at least as decent a rating,
            // and it will make a "better or equal-distance" candidate
            // for anything further left than those stale entries were.
            //
            // Using <= here (not <) is intentional: if ratings[stack top]
            // equals ratings[i], that stack entry is not STRICTLY higher
            // than ratings[i] either (since we're comparing it against
            // ratings[i] as a potential future blocker), so it should
            // also be discarded in favor of keeping the stack "strictly
            // increasing top-to-bottom" as we build it up.
            while (!stack.isEmpty() && ratings[stack.peek()] <= ratings[i]) {
                stack.pop();
            }

            // At this point, if anything remains on the stack, its TOP
            // is the nearest movie to the right of i with a strictly
            // higher rating than ratings[i] -- exactly the answer we want.
            if (!stack.isEmpty()) {
                result[i] = stack.peek();
            }
            // If the stack is empty here, no strictly-higher movie
            // exists to the right of i, so result[i] correctly stays -1.

            // Now push movie i itself onto the stack -- it becomes a
            // candidate "next higher" answer for movies further to the
            // left that we haven't processed yet.
            stack.push(i);
        }

        return result;
    }

    // ---- Simple manual test matching the walkthrough discussed earlier ----
    public static void main(String[] args) {
        NextHigherRatedMovie solver = new NextHigherRatedMovie();

        int[] ratings = {3, 1, 4, 2, 5};

        // Expect: [2, 2, 4, 4, -1]
        //   index 0 (rating 3) -> next higher is index 2 (rating 4)
        //   index 1 (rating 1) -> next higher is index 2 (rating 4)
        //   index 2 (rating 4) -> next higher is index 4 (rating 5)
        //   index 3 (rating 2) -> next higher is index 4 (rating 5)
        //   index 4 (rating 5) -> nothing higher to the right -> -1
        System.out.println(Arrays.toString(solver.nextHigherRating(ratings)));
        System.out.println(Arrays.toString(solver.nextHigherRight(ratings)));
    }
}