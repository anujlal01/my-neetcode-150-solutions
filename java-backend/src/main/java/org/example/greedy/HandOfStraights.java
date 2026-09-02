package org.example.greedy;

/*
Alice has some number of cards and she wants to rearrange the cards into groups so that each group is of size groupSize, and consists of groupSize consecutive cards.

Given an integer array hand where hand[i] is the value written on the ith card and an integer groupSize, return true if she can rearrange the cards, or false otherwise.

Example 1:

Input: hand = [1,2,3,6,2,3,4,7,8], groupSize = 3
Output: true
Explanation: Alice's hand can be rearranged as [1,2,3],[2,3,4],[6,7,8]
 */

import java.util.Arrays;
import java.util.TreeMap;

public class HandOfStraights {
    /**
     * Alice has a bunch of cards, each with a number on it. She wants to arrange them into groups where:
     *
     * Every group has exactly groupSize cards
     * Every group must be consecutive numbers (like 3,4,5 or 6,7,8 — no gaps)
     * Every card must be used exactly once
     *
     * If she can do this perfectly, return true. Otherwise false.
     *
     * Alice has 9 cards, groupSize is 3, so she needs exactly 3 groups.
     * Lay out the cards:
     * Cards: 1, 2, 2, 3, 3, 4, 6, 7, 8
     * Can she form 3 consecutive groups of size 3?
     * Group 1: 1, 2, 3  ✓  (consecutive, size 3)
     * Group 2: 2, 3, 4  ✓  (consecutive, size 3)
     * Group 3: 6, 7, 8  ✓  (consecutive, size 3)
     * Every card used exactly once → true ✅
     *
     * Example 2 — hand = [1,2,3,4,5], groupSize = 4
     * Alice has 5 cards, groupSize is 4. But 5 is not divisible by 4 — she can't split 5 cards into groups of exactly 4. Immediately → false ✅
     *
     *
     *
     * Algorithm
     Observation 1 — Divisibility check first:
     If hand.length % groupSize != 0, it's impossible. You can't form equal groups with leftover cards.
     Observation 2 — Always start a new group from the smallest available card:
     If the smallest card not yet used is value v, it must start a group v, v+1, v+2, ... v+groupSize-1. There is no other choice — no group can end at v or have v in the middle, because that would require a card smaller than v to start it, and v is already the smallest.
     This greedy observation is the heart of the algorithm.

     Algorithm

     1. Check divisibility — if hand.length % groupSize != 0 return false immediately
     2. Count frequency of each card using a map
     3. Sort the unique card values
     4. For each card value (smallest first):

     5. If its count is already 0, skip it (fully used)
     6  Try to form a group starting at this card: need groupSize consecutive cards
     7 For each card in the group v, v+1, ... v+groupSize-1, subtract 1 from its count
     8 If any card in the sequence has count 0, it's impossible — return false


     If all groups formed successfully, return true

     example walkthrough

     Walkthrough — Example 1: hand=[1,2,3,6,2,3,4,7,8], groupSize=3
     Step 1 — Divisibility:
     9 % 3 = 0 ✓ proceed

     Step 2 — Count frequencies:
     Card:  1  2  3  4  6  7  8
     Count: 1  2  2  1  1  1  1

     Step 3 — Sort unique values:
     [1, 2, 3, 4, 6, 7, 8]

     Step 4 — Greedily form groups:
     Smallest available = 1 (count=1)
     Try group starting at 1: need 1, 2, 3
     1 → count 1→0 ✓
     2 → count 2→1 ✓
     3 → count 2→1 ✓
     Counts now: {1:0, 2:1, 3:1, 4:1, 6:1, 7:1, 8:1}

     Smallest available = 2 (count=1, skip 1 since count=0)
     Try group starting at 2: need 2, 3, 4
     2 → count 1→0 ✓
     3 → count 1→0 ✓
     4 → count 1→0 ✓
     Counts now: {1:0, 2:0, 3:0, 4:0, 6:1, 7:1, 8:1}

     Smallest available = 6 (count=1, skip 1,2,3,4 since count=0)
     Try group starting at 6: need 6, 7, 8
     6 → count 1→0 ✓
     7 → count 1→0 ✓
     8 → count 1→0 ✓

     Counts now: {all zeros}

     All cards used, all groups formed → return true ✅


     Walkthrough — Example 2:

     hand=[1,2,3,4,5], groupSize=4
     Step 1 — Divisibility:
     5 % 4 = 1 ≠ 0 → return false immediately ✅
     No need to go further.

     One More Example to Cement the Greedy Logic
     hand = [1,2,3,3,4,5], groupSize = 3
     Counts: {1:1, 2:1, 3:2, 4:1, 5:1}
     Sorted: [1, 2, 3, 4, 5]
     6 % 3 = 0 ✓

     Smallest = 1: try group 1,2,3
     1→0, 2→0, 3→1 ✓
     Counts: {3:1, 4:1, 5:1}

     Smallest = 3: try group 3,4,5
     3→0, 4→0, 5→0 ✓

     All zeros → true ✅
     Now try hand = [1,2,3,3,5,6], groupSize = 3
     Counts: {1:1, 2:1, 3:2, 5:1, 6:1}
     6 % 3 = 0 ✓

     Smallest = 1: try group 1,2,3
     1→0, 2→0, 3→1 ✓
     Counts: {3:1, 5:1, 6:1}

     Smallest = 3: try group 3,4,5
     3→1... need 4 → count of 4 = 0 ❌ FAIL

     return false ✅
     Card 4 doesn't exist — the group starting at 3 can never be completed.Sonnet 4.6
     */


    /**
     * Greedy algorithm — O(n log n) time, O(n) space
     * <p>
     * Core idea: always try to form a group starting from the
     * smallest available card. If the smallest card can't start
     * a valid group, no valid arrangement exists.
     * <p>
     * Why greedy works: the smallest unused card HAS to start a group.
     * It can never be in the middle or end of a group because that
     * would require even smaller cards — which don't exist anymore.
     */
    public static boolean isNStraightHand(int[] hand, int groupSize) {

        // --- Step 1: Divisibility check ---
        // If total cards can't be evenly split into groups of groupSize,
        // it's impossible no matter what. Fail fast.
        if (hand.length % groupSize != 0) return false;

        // --- Step 2: Count frequency of each card ---
        // TreeMap keeps keys in sorted order automatically,
        // so we always process the smallest card first.
        // Key = card value, Value = how many of that card we have
        TreeMap<Integer, Integer> count = new TreeMap<>();
        for (int card : hand) {
            // getOrDefault handles first-time encounter of a card value
            count.put(card, count.getOrDefault(card, 0) + 1);
        }

        // --- Step 3: Greedily form groups from smallest card ---
        // Keep going until all cards are used up
        while (!count.isEmpty()) {

            // The smallest available card — it MUST start a new group.
            // firstKey() gives us the smallest key in the TreeMap.
            int startCard = count.firstKey();

            // Try to build a consecutive group of size groupSize
            // starting from startCard: startCard, startCard+1, ..., startCard+groupSize-1
            for (int i = 0; i < groupSize; i++) {

                int currentCard = startCard + i;

                // Check if this card exists in our hand
                if (!count.containsKey(currentCard)) {
                    // We need currentCard to complete the group
                    // but we don't have it — impossible to form this group
                    return false;
                }

                // Use one copy of this card for the current group
                int remaining = count.get(currentCard) - 1;

                if (remaining == 0) {
                    // All copies of this card are used up — remove it
                    // from the map so it doesn't show up as "available"
                    count.remove(currentCard);
                } else {
                    // Still have copies left — update the count
                    count.put(currentCard, remaining);
                }
            }
            // One complete group formed successfully.
            // Loop back and process the next smallest available card.
        }

        // All cards successfully arranged into valid groups
        return true;
    }

    public static void main(String[] args) {

        // --- Test 1: Classic example ---
        // Groups: [1,2,3], [2,3,4], [6,7,8]
        int[] hand1 = {1, 2, 3, 6, 2, 3, 4, 7, 8};
        System.out.println("Test 1: " + Arrays.toString(hand1) + ", groupSize=3");
        System.out.println("Expected: true  | Got: " + isNStraightHand(hand1, 3));

        // --- Test 2: Not divisible — 5 cards can't form groups of 4 ---
        int[] hand2 = {1, 2, 3, 4, 5};
        System.out.println("\nTest 2: " + Arrays.toString(hand2) + ", groupSize=4");
        System.out.println("Expected: false | Got: " + isNStraightHand(hand2, 4));

        // --- Test 3: Single card groups — every card is its own group ---
        int[] hand3 = {4, 2, 7};
        System.out.println("\nTest 3: " + Arrays.toString(hand3) + ", groupSize=1");
        System.out.println("Expected: true  | Got: " + isNStraightHand(hand3, 1));

        // --- Test 4: Gap in sequence — can't form consecutive group ---
        // Smallest card is 1, needs 1,2,3 but 2 doesn't exist
        int[] hand4 = {1, 3, 4, 5, 6};
        System.out.println("\nTest 4: " + Arrays.toString(hand4) + ", groupSize=3");
        System.out.println("Expected: false | Got: " + isNStraightHand(hand4, 3));

        // --- Test 5: All same cards — can never be consecutive ---
        // groupSize=2 needs pairs like (x, x+1) but we only have 3,3,3,3
        int[] hand5 = {3, 3, 3, 3};
        System.out.println("\nTest 5: " + Arrays.toString(hand5) + ", groupSize=2");
        System.out.println("Expected: false | Got: " + isNStraightHand(hand5, 2));

        // --- Test 6: Two separate valid groups ---
        // Groups: [1,2,3], [4,5,6]
        int[] hand6 = {4, 1, 2, 3, 5, 6};
        System.out.println("\nTest 6: " + Arrays.toString(hand6) + ", groupSize=3");
        System.out.println("Expected: true  | Got: " + isNStraightHand(hand6, 3));

        // --- Test 7: Requires cards to split across groups correctly ---
        // Groups: [1,2,3], [3,4,5] — the two 3s go to different groups
        int[] hand7 = {1, 2, 3, 3, 4, 5};
        System.out.println("\nTest 7: " + Arrays.toString(hand7) + ", groupSize=3");
        System.out.println("Expected: true  | Got: " + isNStraightHand(hand7, 3));

        // --- Test 8: Missing card breaks the chain ---
        // Smallest=3, needs 3,4,5 but 4 is missing
        int[] hand8 = {3, 3, 5, 5, 6, 6};
        System.out.println("\nTest 8: " + Arrays.toString(hand8) + ", groupSize=3");
        System.out.println("Expected: false | Got: " + isNStraightHand(hand8, 3));
    }
}

