package org.example.snowflake;

/*
Understanding the Problem
Array values:

0 = empty spot
1 = person
2 = cake

Distance = number of empty spots (0s) between a person and a cake — NOT the index difference.

The question asks for the shortest distance between ANY person and ANY cake —
so we need the global minimum across all pairs.


Better Approach — O(n)
Key insight: instead of checking every person-cake pair, do two passes:
Left to right pass:
Track the most recent cake seen. For each person, count the 0s between that person and the nearest cake to its LEFT.
Right to left pass:
Track the most recent cake seen. For each person, count the 0s between that person and the nearest cake to its RIGHT.
The answer is the minimum across both passes.


for the example, [1, 0, 2, 0, 0, 1, 0, 2]
Left to Right Pass
We track:

zeroCount — number of 0s seen since the last cake
minDist — global minimum so far
Reset zeroCount = 0 every time we see a cake
Increment zeroCount every time we see a 0
When we see a person — if a cake was seen before, record zeroCount

[1, 0, 2, 0, 0, 1, 0, 2]
 0  1  2  3  4  5  6  7

i=0  val=1 (person)  no cake seen yet       → skip
i=1  val=0           zeroCount = 1
i=2  val=2 (cake)    zeroCount = 0          → reset
i=3  val=0           zeroCount = 1
i=4  val=0           zeroCount = 2
i=5  val=1 (person)  cake seen, zeroCount=2 → minDist = 2
i=6  val=0           zeroCount = 3
i=7  val=2 (cake)    zeroCount = 0          → reset
Left pass result: minDist = 2


Right to Left Pass
Same logic, walking from right to left.
[1, 0, 2, 0, 0, 1, 0, 2]
 0  1  2  3  4  5  6  7

i=7  val=2 (cake)    zeroCount = 0          → reset
i=6  val=0           zeroCount = 1
i=5  val=1 (person)  cake seen, zeroCount=1 → minDist = 1
i=4  val=0           zeroCount = 2
i=3  val=0           zeroCount = 3
i=2  val=2 (cake)    zeroCount = 0          → reset
i=1  val=0           zeroCount = 1
i=0  val=1 (person)  cake seen, zeroCount=1 → minDist = 1
Right pass result: minDist = 1

Final Answer
min(leftPass=2, rightPass=1) = 1

What We Store
Variable        Purpose
zeroCount       0s seen since last cake in current direction
cakeSeen        whether  we've encountered a cake yet in this direction
minDist         global minimum across both passes

 */


/**
 * CakeDistance — two problems:
 *
 * Part 1 — shortestDistance(int[] arr)
 *   Given an array where 0=empty, 1=person, 2=cake,
 *   return the shortest distance (number of 0s) between ANY person and ANY cake.
 *   Returns -1 if no person or no cake exists.
 *   O(n) time, O(1) space — two directional passes.
 *
 * Part 2 — closestCake(int[] arr, int personIndex)
 *   Given a person's index, return the index of the cake they would eat
 *   (the cake with the fewest 0s between them and that person).
 *   No need to handle conflicts or ties.
 *   O(n) time, O(1) space — two directional passes from the person's position.
 */
public class Imp_MinDistanceFromCake {

    // ════════════════════════════════════════════════════════════════════════
    // PART 1 — shortestDistance
    // ════════════════════════════════════════════════════════════════════════

    /**
     * shortestDistance — global minimum 0-distance between any person and
     * any cake.
     *
     * APPROACH — two passes, each O(n):
     *
     *   Pass 1 LEFT → RIGHT: ( minimum distance between cake on LEFT to person)
     *   cake comes, resetzero  and set cake flag to true
     *   0 comes, if cake is seen increment 0 count
     *   if person comes, if cake comes, calculate min distabce
     *
     *     Walk forward tracking zeroCount (0s seen since last cake).
     *     Reset zeroCount = 0 when a cake is seen.
     *     Increment zeroCount when a 0 is seen.
     *     When a person is seen AND a cake was already seen to the left,
     *     zeroCount is the distance from that person to the nearest left cake.
     *     Update minDist.
     *
     *   Pass 2 RIGHT → LEFT:
     *   (( minimum distance between cake on RIGHT to person)
     *     Same logic in reverse — finds the nearest cake to the RIGHT
     *     of each person.
     *
     *   Answer = minimum across both passes.
     *
     * WHY TWO PASSES?
     *   A single left-to-right pass misses cases where the nearest cake
     *   is to the RIGHT of the person.  The second pass covers that direction.
     *
     * @param arr input array (0=empty, 1=person, 2=cake)
     * @return minimum 0-distance, or -1 if no person or no cake
     */
    public static int shortestDistance(int[] arr) {

        if (arr == null || arr.length == 0) {
            return -1;
        }

        int minDist   = Integer.MAX_VALUE; // global minimum found so far
        int zeroCount = 0;                 // 0s seen since the last cake
        boolean cakeSeen = false;          // have we seen a cake in this direction yet

        // ── Pass 1: left → right ─────────────────────────────────────────────
        for (int i = 0; i < arr.length; i++) {

            if (arr[i] == 2) {
                // Cake found — reset zero counter for the next person to the right
                zeroCount = 0;
                cakeSeen  = true;

            } else if (arr[i] == 0) {
                // Empty spot — increment distance counter
                // Only count if a cake has been seen (otherwise these 0s
                // are irrelevant — no cake to the left yet)
                if (cakeSeen) {
                    zeroCount++;
                }

            } else if (arr[i] == 1) {
                // Person found — if a cake exists to the left, record distance
                if (cakeSeen) {
                    minDist = Math.min(minDist, zeroCount);
                }
            }
        }

        // Reset for second pass
        zeroCount = 0;
        cakeSeen  = false;

        // ── Pass 2: right → left ─────────────────────────────────────────────
        for (int i = arr.length - 1; i >= 0; i--) {

            if (arr[i] == 2) {
                // Cake found — reset zero counter for the next person to the left
                zeroCount = 0;
                cakeSeen  = true;

            } else if (arr[i] == 0) {
                if (cakeSeen) {
                    zeroCount++;
                }

            } else if (arr[i] == 1) {
                // Person found — if a cake exists to the right, record distance
                if (cakeSeen) {
                    minDist = Math.min(minDist, zeroCount);
                }
            }
        }

        // If minDist was never updated, no valid person-cake pair exists
        return minDist == Integer.MAX_VALUE ? -1 : minDist;
    }

    // ════════════════════════════════════════════════════════════════════════
    // PART 2 — closestCake  (follow-up)
    // ════════════════════════════════════════════════════════════════════════

    /**
     * closestCake — given a specific person's index, return the index of the
     * cake with the fewest 0s between them.
     *
     * APPROACH — two directional scans from personIndex:
     *
     *   Scan LEFT  (personIndex → 0):
     *     Walk left counting 0s.  Stop at the first cake found.
     *     Record (zeroCount, cakeIndex).
     *
     *   Scan RIGHT (personIndex → n-1):
     *     Walk right counting 0s.  Stop at the first cake found.
     *     Record (zeroCount, cakeIndex).
     *
     *   Return the cake index with the smaller zeroCount.
     *   If only one direction has a cake, return that one.
     *   If no cake in either direction, return -1.
     *
     * NOTE: we stop at the FIRST cake in each direction because we want
     * the nearest cake — any further cake would have a larger zeroCount.
     *
     * @param arr         input array (0=empty, 1=person, 2=cake)
     * @param personIndex index of the person (arr[personIndex] must be 1)
     * @return index of the closest cake, or -1 if no cake exists
     */
    public static int closestCake(int[] arr, int personIndex) {

        if (arr == null || arr.length == 0) {
            return -1;
        }

        // ── Scan LEFT from personIndex ────────────────────────────────────────
        int leftCakeIndex = -1;    // index of nearest cake to the left
        int leftZeros     = -1;    // 0s between person and that cake

        int zeroCount = 0;
        for (int i = personIndex - 1; i >= 0; i--) {
            if (arr[i] == 0) {
                zeroCount++;
            } else if (arr[i] == 2) {
                // First cake to the left — record and stop
                leftCakeIndex = i;
                leftZeros     = zeroCount;
                break;
            }
            // arr[i] == 1 (another person) — keep walking, don't stop
        }

        // ── Scan RIGHT from personIndex ───────────────────────────────────────
        int rightCakeIndex = -1;
        int rightZeros     = -1;

        zeroCount = 0;
        for (int i = personIndex + 1; i < arr.length; i++) {
            if (arr[i] == 0) {
                zeroCount++;
            } else if (arr[i] == 2) {
                // First cake to the right — record and stop
                rightCakeIndex = i;
                rightZeros     = zeroCount;
                break;
            }
        }

        // ── Return the closer cake ────────────────────────────────────────────
        if (leftCakeIndex == -1 && rightCakeIndex == -1) {
            return -1; // no cake in either direction
        }
        if (leftCakeIndex == -1)  return rightCakeIndex; // only right cake exists
        if (rightCakeIndex == -1) return leftCakeIndex;  // only left cake exists

        // Both exist — return the one with fewer 0s between
        return leftZeros <= rightZeros ? leftCakeIndex : rightCakeIndex;
    }

    // ════════════════════════════════════════════════════════════════════════
    // MAIN — tests
    // ════════════════════════════════════════════════════════════════════════

    static int passed = 0, failed = 0;

    static void check(String name, boolean condition) {
        System.out.println((condition ? "  PASS  " : "  FAIL  ") + name);
        if (condition) passed++; else failed++;
    }

    public static void main(String[] args) {

        System.out.println("══════════════════════════════════════════");
        System.out.println(" PART 1 — shortestDistance");
        System.out.println("══════════════════════════════════════════");

        // problem examples
        check("[1,0,2] → 1",
                shortestDistance(new int[]{1, 0, 2}) == 1);
        check("[1,1,2] → 0",
                shortestDistance(new int[]{1, 1, 2}) == 0);

        // full example from walkthrough
        check("[1,0,2,0,0,1,0,2] → 1",
                shortestDistance(new int[]{1, 0, 2, 0, 0, 1, 0, 2}) == 1);

        // cake to the left of person
        check("[2,0,1] → 1",
                shortestDistance(new int[]{2, 0, 1}) == 1);

        // person and cake adjacent — distance 0
        check("[2,1,0] → 0",
                shortestDistance(new int[]{2, 1, 0}) == 0);

        // multiple persons and cakes — global min
        check("[1,0,0,2,0,1,2] → 0  (person at 5 adjacent to cake at 6)",
                shortestDistance(new int[]{1, 0, 0, 2, 0, 1, 2}) == 0);

        // no cake → -1
        check("[1,0,0,1] → -1  (no cake)",
                shortestDistance(new int[]{1, 0, 0, 1}) == -1);

        // no person → -1
        check("[2,0,0,2] → -1  (no person)",
                shortestDistance(new int[]{2, 0, 0, 2}) == -1);

        // cake before person only (right-to-left pass needed)
        check("[2,0,0,0,1] → 3",
                shortestDistance(new int[]{2, 0, 0, 0, 1}) == 3);

        System.out.println();
        System.out.println("══════════════════════════════════════════");
        System.out.println(" PART 2 — closestCake (follow-up)");
        System.out.println("══════════════════════════════════════════");

        // [1, 0, 2, 0, 0, 1, 0, 2]
        //  0  1  2  3  4  5  6  7
        int[] arr = {1, 0, 2, 0, 0, 1, 0, 2};

        // person at index 0: no cake to left, cake at index 2 with 1 zero → index 2
        check("person@0 → cake@2",
                closestCake(arr, 0) == 2);

        // person at index 5: cake at 2 (2 zeros) vs cake at 7 (1 zero) → index 7
        check("person@5 → cake@7  (1 zero right vs 2 zeros left)",
                closestCake(arr, 5) == 7);

        // only cake to the left
        check("[2,0,1] person@2 → cake@0",
                closestCake(new int[]{2, 0, 1}, 2) == 0);

        // only cake to the right
        check("[1,0,2] person@0 → cake@2",
                closestCake(new int[]{1, 0, 2}, 0) == 2);

        // no cake at all → -1
        check("[1,0,0,1] person@0 → -1",
                closestCake(new int[]{1, 0, 0, 1}, 0) == -1);

        // adjacent cake to the right wins over farther left cake
        check("[2,0,0,1,2] person@3 → cake@4  (0 zeros right vs 2 zeros left)",
                closestCake(new int[]{2, 0, 0, 1, 2}, 3) == 4);

        System.out.println();
        System.out.printf("══ Results: %d passed, %d failed ══%n", passed, failed);
    }
}
