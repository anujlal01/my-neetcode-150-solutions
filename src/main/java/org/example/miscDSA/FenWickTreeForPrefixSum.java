package org.example.miscDSA;

/*
A Fenwick Tree (Binary Indexed Tree / BIT) is a compact data structure used to efficiently
compute prefix sums (and similar operations) with updates.

A Fenwick Tree (also called Binary Indexed Tree / BIT) answers prefix sum queries and handles
point updates in O(log n) — but with a much simpler implementation than a segment tree.

It is essentially a clever encoding of partial sums using binary indexing, much simpler
than a segment tree.

Instead of every index storing just its own value, each index i in the BIT stores the sum of a specific range of elements.
The range size is determined by the lowest set bit of i.



Fenwick Tree improves both:
prefix sum → O(log n)
update → O(log n)
 */
public class FenWickTreeForPrefixSum {

    /*
LSB is last set bit

Fenwick Tree uses 1-based indexing.
For an index i, it stores:
tree[i] = sum of elements from (i - LSB(i) + 1) to i

Example array
Index:  1  2  3  4  5
Array: [2, 1, 5, 3, 4]

Build intuition (what each node stores)

We compute LSB:

i	binary	LSB(i)	range stored
1	0001	    1	    [1..1]
2	0010	    2	    [1..2]
3	0011	    1	    [3..3]
4	0100	    4	    [1..4]
5	0101	    1	    [5..5]


Example Array
Index:  1    2    3    4    5    6    7    8
Array: [2,   4,   3,   1,   6,   7,   2,   5]
The BIT array after building:
BIT[1] = 2          (owns 1 element:  arr[1])
BIT[2] = 6          (owns 2 elements: arr[1..2])
BIT[3] = 3          (owns 1 element:  arr[3])
BIT[4] = 10         (owns 4 elements: arr[1..4])
BIT[5] = 6          (owns 1 element:  arr[5])
BIT[6] = 13         (owns 2 elements: arr[5..6])
BIT[7] = 2          (owns 1 element:  arr[7])
BIT[8] = 30         (owns 8 elements: arr[1..8])
Visually:
BIT index:  1    2    3    4    5    6    7    8
            2    6    3   10    6   13    2   30
            ↑    ↑↑   ↑  ↑↑↑↑  ↑   ↑↑   ↑  ↑↑↑↑↑↑↑↑
            |    ||   |   |||   |   |    |
           [1] [1,2] [3] [1-4] [5] [5,6] [7]  [1-8]


    LSB (Lowest Set Bit)?
    i = 12  =>  binary = 1100   LSB = 0100 = 4
    i = 10  =>  binary = 1010   LSB = 0010 = 2
    i = 6 =>  binary = 0110     LSB = 0010 = 2

    So LSB gives the smallest power of 2 that divides the number.
    lsb = i & (-i)


lets take this example
Index:  1  2  3  4  5  6  7  8
Array: [2, 4, 3, 1, 6, 7, 2, 5]
calculate prefix sum(8). walk through steps

    Algorithm prefix sum
    while (i > 0) {
        sum += bit[i];
        i -= (i & -i);
    }

Step-by-Step Walkthrough
STEP 1: Current:i = 8 ==> binary = 1000
Compute:
LSB(8) = 8 & -8 =8    [8 = 1000.  LSB is 8]

BIT node: bit[8] = (i - LSB(i) + 1) to i ==>  8-8 + 1 to 8 =>  1 to 8 ==>  sum of [1..8] = 30

Now jump backward:
 i = i - (i & -i); => 8 - (8 & -8)  = 8 -8 =0
i = 8 - 8 = 0
STEP 2
Now:i = 0
Loop stops.
Final answer:
30

example 2 for update
Fenwick Update Algorithm
Update logic:
while (i <= n) {
    bit[i] += delta;
    i += (i & -i);
}

Index:  1    2    3    4    5    6    7    8
Array: [2,   4,   3,   1,   6,   7,   2,   5]

let update index 8 value from 5 to 7

Current:i = 8
binary = 1000
LSB(8) = 8

Update:
bit[8] += 2
Old:bit[8] = 30

New: bit[8] = 32

bit[8] covers [1..8]
and index 8 belongs to that range.


STEP 2 — Jump Forward
Equation:
i = i + LSB(i)
So:
i = 8 + 8 = 16

STEP 3
Check loop:
16 > n
where:n = 8
So stop.

Final Updated BIT
Only one node changed:
BIT Index	Old	New
8	        30	32
Everything else stays same.

     */


    /*
     * BIT array (Fenwick Tree).
     * We use 1-based indexing, so index 0 is unused.
     */
    private int[] bit;

    /*
     * Size of original array.
     */
    private int n;

    /*
     * Constructor builds Fenwick Tree from input array.
     */
    public FenWickTreeForPrefixSum(int[] arr) {

        this.n = arr.length;

        /*
         * BIT needs n + 1 size because we use 1-based indexing.
         */
        this.bit = new int[n + 1];

        /*
         * Build tree by inserting each element.
         * Each insertion is O(log n), total O(n log n).
         */
        for (int i = 0; i < n; i++) {

            /*
             * Convert 0-based index to 1-based index.
             */
            update(i + 1, arr[i]);
        }
    }

    /*
     * Computes prefix sum from 1 to i (inclusive).
     *
     * //sum(l, r) = prefix_sum(r) - prefix_sum(l - 1)
     */
    public int prefixSum(int i) {

        int sum = 0;

        /*
         * Traverse downward using LSB jumps.
         *
         * At each step, we add a precomputed block sum.
         */
        while (i > 0) {

            /*
             * Add contribution of current node.
             * This node stores sum of a range ending at i.
             */
            sum += bit[i];

            /*
             * Move to previous responsible segment.
             * This removes the last set bit contribution.
             */
            i -= (i & -i);
        }

        return sum;
    }

    /*
     * Range sum query: sum from l to r (1-based indexing).
     */
    public int rangeSum(int l, int r) {

        /*
         * Use prefix sums:
         * sum(l, r) = prefix(r) - prefix(l - 1)
         */
        return prefixSum(r) - prefixSum(l - 1);
    }

    /*
     * Point update: add value to index i.
     */
    public void update(int i, int delta) {

        /*
         * Traverse upward using LSB jumps.
         *
         * We update all ranges that include index i.
         */
        while (i <= n) {

            /*
             * Add delta to current BIT node.
             */
            bit[i] += delta;

            /*
             * Move to next responsible node.
             *
             * This moves to next range covering this index.
             */
            i += (i & -i);
        }
    }

    /*
     * Main method for testing Fenwick Tree.
     */
    public static void main(String[] args) {

        /*
         * Example array.
         */
        int[] arr = {2, 1, 5, 3, 4};

        /*
         * Build Fenwick Tree.
         */
        FenWickTreeForPrefixSum ft = new FenWickTreeForPrefixSum(arr);

        /*
         * Test prefix sums.
         */
        System.out.println(ft.prefixSum(1));
        // 2

        System.out.println(ft.prefixSum(3));
        // 2 + 1 + 5 = 8

        System.out.println(ft.prefixSum(5));
        // 2 + 1 + 5 + 3 + 4 = 15

        /*
         * Test range sum.
         */
        System.out.println(ft.rangeSum(2, 4));
        // 1 + 5 + 3 = 9

        System.out.println(ft.rangeSum(1, 5));
        // 15

        /*
         * Perform update: add 10 at index 3 (1-based)
         */
        ft.update(3, 10);

        /*
         * After update array becomes:
         * [2, 1, 15, 3, 4]
         */

        /*
         * Test again after update.
         */
        System.out.println(ft.prefixSum(3));
        // 2 + 1 + 15 = 18

        System.out.println(ft.rangeSum(2, 4));
        // 1 + 15 + 3 = 19
    }
}

