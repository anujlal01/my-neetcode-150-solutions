package org.example.servicenow;


import java.util.Arrays;

public class maxStockProfit {

    /*
     * Find the maximum profit that can be obtained
     * using at most k stock transactions.
     *
     * One transaction = BUY + SELL.
     *
     * Example:
     *
     * prices = [3, 2, 6, 5, 0, 3]
     * k = 2
     *
     * Answer = 7
     */
    public static int maxProfit(int k, int[] prices) {

        /*
         * If there are no prices, there is nothing
         * we can buy or sell.
         *
         * Similarly, if k == 0, we are not allowed
         * to make any transaction.
         */
        if (prices == null || prices.length == 0 || k == 0) {
            return 0;
        }


        int n = prices.length;


        /*
         * -------------------------------------------------
         * IMPORTANT OPTIMIZATION
         * -------------------------------------------------
         *
         * We can never make more than n / 2 transactions.
         *
         * Every transaction requires:
         *
         *     BUY -> SELL
         *
         * Therefore, if k >= n / 2, the problem becomes
         * equivalent to unlimited transactions.
         *
         * Example:
         *
         * prices = [3, 2, 6, 5, 0, 3]
         * n = 6
         *
         * Maximum useful transactions = 6 / 2 = 3
         *
         * If k >= 3, we don't need the DP below.
         */
        if (k >= n / 2) {

            int profit = 0;

            /*
             * With unlimited transactions, whenever
             * tomorrow's price is higher than today's,
             * we can capture that increase.
             *
             * Example:
             *
             * 2 -> 6
             *
             * contributes:
             *
             * 6 - 2 = 4
             */
            for (int i = 1; i < n; i++) {

                /*
                 * Only take positive price differences.
                 *
                 * If price goes down, we simply don't
                 * make a transaction.
                 */
                if (prices[i] > prices[i - 1]) {
                    profit += prices[i] - prices[i - 1];
                }
            }

            return profit;
        }


        /*
         * -------------------------------------------------
         * DP ARRAYS
         * -------------------------------------------------
         *
         * hold[t]:
         *
         * Maximum profit after using at most t
         * transactions while CURRENTLY HOLDING
         * a stock.
         *
         *
         * cash[t]:
         *
         * Maximum profit after using at most t
         * transactions while NOT HOLDING a stock.
         */
        int[] hold = new int[k + 1];
        int[] cash = new int[k + 1];


        /*
         * Initially, all hold states are invalid.
         *
         * We cannot claim that we are holding a stock
         * before buying one.
         *
         * Use Integer.MIN_VALUE / 2 rather than
         * Integer.MIN_VALUE itself.
         *
         * This gives us some safety when performing
         * arithmetic such as:
         *
         * hold[t] + price
         */
        Arrays.fill(hold, Integer.MIN_VALUE / 2);


        /*
         * cash[] is initialized to 0.
         *
         * This is correct because before making any
         * transaction, our profit is zero.
         */
        Arrays.fill(cash, 0);


        /*
         * Process each day's stock price.
         */
        for (int price : prices) {

            /*
             * Try every possible transaction count.
             *
             * t = 1 means:
             *     at most 1 transaction
             *
             * t = 2 means:
             *     at most 2 transactions
             *
             * ...
             *
             * t = k means:
             *     at most k transactions
             */
            for (int t = 1; t <= k; t++) {


                /*
                 * ------------------------------------------------
                 * UPDATE HOLD
                 * ------------------------------------------------
                 *
                 * We have two choices:
                 *
                 * 1. Continue holding the stock:
                 *
                 *       hold[t]
                 *
                 * 2. Buy the stock today:
                 *
                 *       cash[t - 1] - price
                 *
                 * Why cash[t - 1]?
                 *
                 * Before starting this transaction, we can
                 * have completed at most t - 1 transactions.
                 *
                 * Then we spend 'price' to buy today's stock.
                 */
                hold[t] = Math.max(
                        hold[t],
                        cash[t - 1] - price
                );


                /*
                 * ------------------------------------------------
                 * UPDATE CASH
                 * ------------------------------------------------
                 *
                 * Again, two choices:
                 *
                 * 1. Do nothing and continue not holding:
                 *
                 *       cash[t]
                 *
                 * 2. Sell the stock today:
                 *
                 *       hold[t] + price
                 *
                 * Selling realizes the profit.
                 */
                cash[t] = Math.max(
                        cash[t],
                        hold[t] + price
                );
            }
        }


        /*
         * At the end, we want to have SOLD our stock.
         *
         * Therefore we use cash[k], not hold[k].
         *
         * cash[k] represents the maximum profit after
         * completing at most k transactions and holding
         * no stock.
         */
        return cash[k];
    }


    public static void main(String[] args) {

        int[] prices = {
                3, 2, 6, 5, 0, 3
        };

        int k = 2;


        int result = maxProfit(k, prices);


        System.out.println(
                "Maximum profit = " + result
        );
    }
}
