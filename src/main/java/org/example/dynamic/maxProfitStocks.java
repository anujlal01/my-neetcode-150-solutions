package org.example.dynamic;

/*
You are given an array prices where prices[i] is the price of a given stock on the ith day.
Find the maximum profit you can achieve. You may complete as many transactions as you like
(i.e., buy one and sell one share of the stock multiple times) with the following restrictions:
After you sell your stock, you cannot buy stock on the next day (i.e., cooldown one day).
Note: You may not engage in multiple transactions simultaneously
(i.e., you must sell the stock before you buy again).

Example 1: Input: prices = [1,2,3,0,2]
Output: 3
Explanation: transactions = [buy, sell, cooldown, buy, sell]

Example 2: Input: prices = [1]
Output: 0
lets first go through algorith and walk through one/two cases and understand before code
 */
public class maxProfitStocks {
    /*
    At any day i, you can be in 3 possible states:

    1. HOLD: You currently own a stock  Either: you bought today, OR=  ou were already holding
    2. SELL (just sold today) You sold stock today This triggers the cooldown
    3. REST (cooldown / doing nothing) uou are not holding stock. Includes: cooldown day or just idle
    */

 /*   For each day i:

    HOLD
    You either:
    keep holding
    or buy today (only allowed from REST)
    hold[i] = max(hold[i-1], rest[i-1] - price[i])

    SELL
    You must have been holding before:
    sell[i] = hold[i-1] + price[i]
    REST

    You either:
    stay resting
    or come from selling (cooldown)
    rest[i] = max(rest[i-1], sell[i-1])


Example 1:
prices = [1,2,3,0,2]
Let’s track:
Day	Price	HOLD	SELL	REST
0	    1	-1	    0	    0

(Explanation: buy → -1)

Day 1 (price = 2)
hold = max(-1, 0 - 2 = -2) = -1
sell = -1 + 2 = 1
rest = max(0, 0) = 0

Day 2 (price = 3)
hold = max(-1, 0 - 3 = -3) = -1
sell = -1 + 3 = 2
rest = max(0, 1) = 1

Day 3 (price = 0)
hold = max(-1, 1 - 0 = 1) = 1 ✅ (buy again after cooldown)
sell = -1 + 0 = -1
rest = max(1, 2) = 2

Day 4 (price = 2)
hold = max(1, 2 - 2 = 0) = 1
sell = 1 + 2 = 3 ✅
rest = max(2, -1) = 2
✅ Final Answer
max(sell, rest) = max(3, 2) = 3

  */
    public static int maxProfit(int[] prices) {
        if (prices == null || prices.length == 0) return 0;

        int hold = -prices[0]; // bought stock on day 0
        int sell = 0;         // no sell yet
        int rest = 0;         // no action

        for (int i = 1; i < prices.length; i++) {
            int prevHold = hold;
            int prevSell = sell;
            int prevRest = rest;

            // transitions
            hold = Math.max(prevHold, prevRest - prices[i]);
            sell = prevHold + prices[i];
            rest = Math.max(prevRest, prevSell);
        }

        return Math.max(sell, rest);
    }

    public static void main(String[] args) {

        // Test Case 1
        int[] prices1 = {1, 2, 3, 0, 2};
        System.out.println("Test 1 Expected: 3, Got: " + maxProfit(prices1));

        // Test Case 2
        int[] prices2 = {1};
        System.out.println("Test 2 Expected: 0, Got: " + maxProfit(prices2));

        // Test Case 3 (edge: decreasing prices)
        int[] prices3 = {5, 4, 3, 2, 1};
        System.out.println("Test 3 Expected: 0, Got: " + maxProfit(prices3));

        // Test Case 4 (multiple opportunities)
        int[] prices4 = {1, 2, 4};
        System.out.println("Test 4 Expected: 3, Got: " + maxProfit(prices4));

        // Test Case 5 (cooldown impact)
        int[] prices5 = {6, 1, 6, 4, 3, 0, 2};
        System.out.println("Test 5 Expected: 7, Got: " + maxProfit(prices5));
    }
}

