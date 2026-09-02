package org.example.amazon;

/*
The problem, in plain terms:

You have n cities, each with a population[i]. You also have a binary string unit of the same length, where '1' at index i means there's a security unit stationed at city i, and '0' means no unit there. A city counts as "protected" if it has a security unit at it.

The twist: each unit at index i > 0 can optionally move one step left (to index i-1), but only once, and only if it actually helps. You want to choose, for each unit, whether it stays put or moves left by one, to maximize the total population of all protected cities at the end.

The catch that makes this non-trivial: two units can't both end up "active" at the same final position — if a unit moves left into a spot that's already occupied (or two units both try to move into the same spot), that's invalid. So this isn't just "greedily move every unit if population[i-1] > population[i]" — because unit movements can collide with each other or with a stationary unit, and moving one unit might block a neighboring unit's better move.

Walking through the given example: population = [10,5,8,9,6], unit = "01101"

Units exist at indices {1, 2, 4} (where the string has '1').

Baseline (no moves): protected = {1,2,4} → population sum = 5+8+6 = 19
Try moving unit at index 2 → index 1: but index 1 already has a unit... wait, the example shows unit="10101" after this move, meaning the unit that was at index 1 must have logically been absorbed/the move represents index-2's unit landing at index 1 while somehow index 1's original unit also ends up counted, OR more likely: the notation is showing the resulting occupied-position set, not a literal string transformation of the original bits. Looking at the given result protected = {0,2,4} with sum 10+8+6=24 — so this move actually made the unit originally at index 1 move to index 0 (not the unit at index 2). The example's arrow notation idx2→idx1 might be a typo/mislabel in the source; the real move being illustrated is "the unit at index 1 relocates to index 0," giving protected set {0,2,4} = 10+8+6=24.
Second scenario: additionally move the unit at index 4 → index 3: unit="10110", protected = {0,2,3} → sum = 10+8+9=27. This is the maximum found.

So the effective strategy: for each unit (scanning appropriately), decide independently whether relocating it one step left increases the total, as long as that target position isn't already claimed by another unit's final position.

e want to decide which units should move so that the total population of protected cities is as large as possible.
Two units cannot protect the same city.
A unit can move at most one position to the left.

example
population = [10, 5, 8, 9, 6]
unit       = [ 0, 1, 1, 0, 1]

Units:       1    2       4
Population:  5    8       6
Total = 19

Tracing your code against the example: population=[10,5,8,9,6], unit="01101"

i	unit[i]	oldBest	oldMove	    stay	currentMove	            best	        move
0	'0'	        —	    —	    —	        —	                0	            -inf
1	'1'	        0	    -inf	0+5=5	unit[0]='0' → 0+10=10	10	            10
2	'1'	        10	     10	    10+8=18	unit[1]='1' → 10+5=15	18	            15
3	'0'	        —	    —	    —	        —	                18 (unchanged)	-inf
4	'1'	        18	     -inf	18+6=24	unit[3]='0' → 18+9=27	27	            27




 */
public class cityProtection {

    /**
     * best[-1] = 0                              (conceptual base case)
     * <p>
     * For i = 0 .. n-1:
     * if unit[i] == '0':
     * best[i] = best[i-1]
     * move[i] = -infinity
     * if unit[i] == '1':
     * stay[i] = best[i-1] + population[i]
     * move[i] = -infinity                          if i == 0
     * = move[i-1] + population[i-1]         if i>0 and unit[i-1]=='1'
     * = best[i-1] + population[i-1]         if i>0 and unit[i-1]=='0'
     * best[i] = max(stay[i], move[i])
     * <p>
     * answer = best[n-1]
     */
    public long maxProtectedPopulation(int[] population, String unit) {
        int n = population.length;

        // Rolling variable representing best[i-1] as we enter each
        // iteration. Starts as the conceptual best[-1] = 0 (empty prefix).
        long bestPrev = 0L;

        // Rolling variable representing move[i-1]. No unit processed
        // yet, so there's no move-state to start with -- impossible.
        long movePrev = Long.MIN_VALUE / 2;

        // These will hold best[i] and move[i] for the CURRENT i, computed
        // fresh each iteration from bestPrev/movePrev before overwriting them.
        long bestCurr;
        long moveCurr;

        for (int i = 0; i < n; i++) {

            if (unit.charAt(i) == '0') {
                // best[i] = best[i-1]  -> carry forward unchanged.
                bestCurr = bestPrev;
                // move[i] = -infinity  -> no unit here, no move-state survives.
                moveCurr = Long.MIN_VALUE / 2;

            } else {
                // stay[i] = best[i-1] + population[i]
                long stay = bestPrev + population[i];

                // move[i] = ... (three-way piecewise definition)
                if (i == 0) {
                    // Can't move left from index 0 -- no city further left.
                    moveCurr = Long.MIN_VALUE / 2;
                } else if (unit.charAt(i - 1) == '1') {
                    // A unit existed at i-1: to avoid collision, we can
                    // only extend from move[i-1] (that unit having ALSO
                    // moved away, vacating i-1 for us).
                    moveCurr = movePrev + population[i - 1];
                } else {
                    // No unit at i-1: moving there is unconstrained,
                    // extend freely from best[i-1].
                    moveCurr = bestPrev + population[i - 1];
                }

                // best[i] = max(stay[i], move[i])
                bestCurr = Math.max(stay, moveCurr);
            }

            // Before moving to i+1, the CURRENT values become the
            // "previous" values for the next iteration.
            bestPrev = bestCurr;
            movePrev = moveCurr;
        }

        // answer = best[n-1] -- after the loop, bestPrev holds best[n-1].
        return bestPrev;
    }

    // ---- Manual test matching the earlier walkthrough ----
    public static void main(String[] args) {
        cityProtection solver = new cityProtection();
        int[] population = {10, 5, 8, 9, 6};
        String unit = "01101";

        // Expected trace (best[-1]=0, move[-1]=-inf):
        //   i=0 ('0'): best[0]=best[-1]=0, move[0]=-inf
        //   i=1 ('1'): stay=best[0]+5=5; unit[0]='0' -> move[1]=best[0]+pop[0]=0+10=10
        //              best[1]=max(5,10)=10
        //   i=2 ('1'): stay=best[1]+8=18; unit[1]='1' -> move[2]=move[1]+pop[1]=10+5=15
        //              best[2]=max(18,15)=18
        //   i=3 ('0'): best[3]=best[2]=18, move[3]=-inf
        //   i=4 ('1'): stay=best[3]+6=24; unit[3]='0' -> move[4]=best[3]+pop[3]=18+9=27
        //              best[4]=max(24,27)=27
        // answer = best[4] = 27
        System.out.println(solver.maxProtectedPopulation(population, unit)); // 27
    }
}