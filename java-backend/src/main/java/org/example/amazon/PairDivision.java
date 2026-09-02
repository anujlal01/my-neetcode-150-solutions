package org.example.amazon;

/*
LeetCode 1010: "Pairs of Songs With Total Durations Divisible by 60."

Given an integer array price containing the prices of n products and an integer x,
find the number of pairs of distinct products (i, j) where i < j such that:

(price[i] + price[j]) is divisible by x
Example
n = 5
x = 60
price = [31, 25, 85, 29, 35]

Valid pairs:

(31, 29) → 60
(25, 35) → 60
(85, 35) → 120

Answer:

3


Process in order

prices = [31, 25, 85, 29, 35]

have we seen needed reaminder as previous remiander?
Current price	Remainder	Needed remainder	needed rem seen as remainder?	New pairs
31	            31	        29	                No	                            0
25	            25	        35	                No	                            0
85	            25	        35	                No	                             0
29	            29	        31	                Yes:31	                        1
35	            35	        25	                Yes: 25, 85	                    2


Finds the number of pairs (i, j) such that price[i] + price[j] is divisible by x.
     *
     * Core idea: (a + b) % x == 0  <=>  (a % x + b % x) % x == 0

 */

import java.util.HashMap;
import java.util.Map;

public class PairDivision {

    /**
     * Finds the number of pairs (i, j) such that price[i] + price[j] is divisible by x.
     * <p>
     * Core idea: (a + b) % x == 0  <=>  (a % x + b % x) % x == 0
     * Since 0 <= a%x < x and 0 <= b%x < x, their sum (a%x + b%x) can only be 0 or exactly x.
     * So instead of comparing every pair of prices directly (O(n^2)), we group prices by
     * their remainder mod x, and match up complementary remainder groups.
     */


    public static long countPairs(int[] price, int x) {

        // remainderCount[r] = number of previously seen prices
        // whose remainder when divided by x is r.
        //
        // Example:
        // x = 5
        // If we have already seen prices 10, 12, 17:
        //
        // 10 % 5 = 0
        // 12 % 5 = 2
        // 17 % 5 = 2
        //
        // remainderCount[0] = 1
        // remainderCount[2] = 2
        int[] remainderCount = new int[x];

        // Use long because the number of pairs can be
        // as large as n * (n - 1) / 2.
        long pairs = 0;

        // Process each price from left to right.
        //
        // Because we only look at previously seen elements,
        // every pair (i, j) is counted exactly once with i < j.
        for (int i = 0; i < price.length; i++) {

            // Find the remainder of the current price.
            int remainder = price[i] % x;

            // We need another number whose remainder makes
            // the total remainder equal to 0 modulo x.
            //
            // Example:
            // x = 10
            // current remainder = 3
            // needed remainder = 10 - 3 = 7
            //
            // 3 + 7 = 10, which is divisible by 10.
            int neededRemainder = (x - remainder) % x;

            // remainderCount[neededRemainder] tells us
            // how many PREVIOUS prices can form a valid pair
            // with the current price.
            //
            // Important:
            // We check the previous prices BEFORE adding
            // the current price to remainderCount.
            //
            // This guarantees that we only count pairs of
            // DISTINCT indices and maintain i < j.
            pairs += remainderCount[neededRemainder];

            // Now add the current price to the map/count.
            // It can be used as a "previously seen" price
            // when we process future elements.
            remainderCount[remainder]++;
        }

        return pairs;
    }
}