package org.example.slidingwindow;

/**
 * You are given an array prices where prices[i] is the price of a given stock on the ith day.
 * <p>
 * You want to maximize your profit by choosing a single day to buy one stock and choosing a different day in the future to sell that stock.
 * <p>
 * Return the maximum profit you can achieve from this transaction. If you cannot achieve any profit, return 0.
 * <p>
 * Example 1:
 * <p>
 * Input: prices = [7,1,5,3,6,4]
 * Output: 5
 * Explanation: Buy on day 2 (price = 1) and sell on day 5 (price = 6), profit = 6-1 = 5.
 * Note that buying on day 2 and selling on day 1 is not allowed because you must buy before you sell.
 * Example 2:
 * <p>
 * Input: prices = [7,6,4,3,1]
 * Output: 0
 * Explanation: In this case, no transactions are done and the max profit = 0.
 */
public class besttimestock {

    /*
minPrice → lowest price seen so far
maxProfit → best profit so far
Steps:
Initialize:
minPrice = ∞
maxProfit = 0

For each price:
    update minPrice
    compute profit
    update maxProfit

 Dry Run (Example 1)
prices = [7,1,5,3,6,4]
Day	Price	minPrice = min(minPrice, price)	Profit = price - minPrice	maxProfit
0	7	    min(∞,7)=7	                                0	                0
1	1	    min(7,1)=1	                                0	                0
2	5	    min(1,5)=1	                                5-1=4	            4
3	3	    min(1,3)=1	                                3-1=2	            4
4	6	    min(1,6)=1	                                6-1=5	            5 ✅
5	4	    min(1,4)=1	                                4-1=3	            5
*/


    public static int maxProfit(int[] prices) {
        int minPrice = Integer.MAX_VALUE;
        int maxProfit = 0;

        for (int price : prices) {
            minPrice = Math.min(minPrice, price);
            int profit = price - minPrice;
            maxProfit = Math.max(maxProfit, profit);
        }

        return maxProfit;
    }

    public static void main(String[] args) {
        int[] prices = {7, 1, 5, 3, 6, 4};
        System.out.println("Max Profit = " + maxProfit(prices));
    }
}


