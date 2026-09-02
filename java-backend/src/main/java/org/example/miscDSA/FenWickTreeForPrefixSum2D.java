package org.example.miscDSA;

/*
A 2D Fenwick Tree (2D Binary Indexed Tree) extends the 1D Fenwick Tree idea from:
prefix sums on arrays
to:
prefix sums on matrices
It supports efficient:
a. point updates
b. submatrix sum queries

in:
O(log rows * log cols)


Suppose we have a matrix:
  [1, 2, 3],
  [4, 5, 6],
  [7, 8, 9]


We want operations like:
Point Update
matrix[2][3] += 5

Rectangle Sum Query
Compute sum of:
(row1,col1) → (row2,col2)

Example:
sum of rectangle:
(1,1) → (2,2)

1 2
4 5
= 12

What does bit[r][c] store?

It stores the sum of rectangle:

[
  r - LSB(r) + 1 ... r
]
x
[
  c - LSB(c) + 1 ... c
]

Suppose:
r = 6
c = 4
Binary:
6 = 0110 → LSB = 2
4 = 0100 → LSB = 4
So: bit[6][4] stores rectangle:
Rows: 6 - 2 + 1 → 6 = 5 → 6
Cols:4 - 4 + 1 → 4 =1 → 4

So: bit[6][4] stores: rows [5..6]  cols [1..4]



 */
public class FenWickTreeForPrefixSum2D {
    /*
    query:
    sum = 0
r = row
while (r > 0) {
    c = col
    while (c > 0) {
        sum += bit[r][c]
        c -= (c & -c)
    }
    r -= (r & -r)
}

Suppose query: prefixSum(6,6)
Traversal may visit:
(6,6)
(6,4)
(4,6)
(4,4)
Each contributes a precomputed rectangle.
Together they exactly tile the prefix rectangle.


Update Algorithm
while (r <= rows) {
    c = col
    while (c <= cols) {
        bit[r][c] += delta
        c += (c & -c)
    }
    r += (r & -r)
}

Time Complexity
Operation	Complexity
Point Update	O(logR * logC)
Prefix Query	O(logR * logC)
Rectangle Query	O(logR * logC)
     */

    /*
     * 2D Binary Indexed Tree (Fenwick Tree).
     *
     * We use 1-based indexing.
     *
     * bit[r][c] stores a partial rectangle sum.
     */
    private int[][] bit;

    /*
     * Original matrix.
     *
     * We keep a copy so we can compute update delta:
     *
     * delta = newValue - oldValue
     */
    private int[][] matrix;

    /*
     * Number of rows.
     */
    private int rows;

    /*
     * Number of columns.
     */
    private int cols;

    /*
     * Constructor.
     *
     * Builds 2D Fenwick Tree from input matrix.
     */
    public FenWickTreeForPrefixSum2D(int[][] input) {

        /*
         * Store matrix dimensions.
         */
        this.rows = input.length;
        this.cols = input[0].length;

        /*
         * Create copy of original matrix.
         */
        this.matrix = new int[rows][cols];

        /*
         * Allocate BIT array.
         *
         * +1 because Fenwick Tree uses 1-based indexing.
         */
        this.bit = new int[rows + 1][cols + 1];

        /*
         * Build Fenwick Tree.
         *
         * Insert each matrix value using update().
         */
        for (int r = 0; r < rows; r++) {

            for (int c = 0; c < cols; c++) {

                /*
                 * Use point update to build BIT.
                 */
                update(r, c, input[r][c]);
            }
        }
    }

    /*
     * Point update.
     *
     * Sets matrix[row][col] = newValue
     */
    public void update(int row, int col, int newValue) {

        /*
         * Compute difference between new and old value.
         *
         * Fenwick Tree updates are delta-based.
         */
        int delta = newValue - matrix[row][col];

        /*
         * Update original matrix.
         */
        matrix[row][col] = newValue;

        /*
         * Convert to 1-based indexing.
         */
        int r = row + 1;

        /*
         * Traverse downward/rightward through BIT.
         *
         * We update all rectangles containing this point.
         */
        while (r <= rows) {

            /*
             * Start column traversal.
             */
            int c = col + 1;

            while (c <= cols) {

                /*
                 * Add delta to current BIT rectangle.
                 */
                bit[r][c] += delta;

                /*
                 * Move to next responsible column block.
                 *
                 * c += LSB(c)
                 */
                c += (c & -c);
            }

            /*
             * Move to next responsible row block.
             *
             * r += LSB(r)
             */
            r += (r & -r);
        }
    }

    /*
     * Computes prefix rectangle sum:
     *
     * (0,0) -> (row,col)
     *
     * inclusive
     */
    public int prefixSum(int row, int col) {

        /*
         * Result accumulator.
         */
        int sum = 0;

        /*
         * Convert to 1-based indexing.
         */
        int r = row + 1;

        /*
         * Traverse upward through row blocks.
         */
        while (r > 0) {

            /*
             * Start column traversal.
             */
            int c = col + 1;

            /*
             * Traverse leftward through column blocks.
             */
            while (c > 0) {

                /*
                 * Add current precomputed rectangle.
                 */
                sum += bit[r][c];

                /*
                 * Move to previous column block.
                 *
                 * c -= LSB(c)
                 */
                c -= (c & -c);
            }

            /*
             * Move to previous row block.
             *
             * r -= LSB(r)
             */
            r -= (r & -r);
        }

        return sum;
    }

    /*
     * Rectangle sum query.
     *
     * Returns sum of rectangle:
     *
     * (row1,col1) -> (row2,col2)
     *
     * inclusive
     */
    public int rangeSum(int row1, int col1, int row2, int col2) {

        /*
         * Use 2D inclusion-exclusion.
         *
         * total
         * - upper strip
         * - left strip
         * + overlap added back
         *
         * For rectangle sum: sum(r1,c1,r2,c2)=
                                prefix(r2,c2) - prefix(r1-1,c2) - prefix(r2,c1-1) + prefix(r1-1,c1-1)
        Pattern:
            start with full rectangle
            subtract top strip
            subtract left strip
            add overlap back  ( this part removed twice one by top strip and other by left strip. thas why we ared back)
         */
        return
                prefixSum(row2, col2)
                        - prefixSum(row1 - 1, col2)
                        - prefixSum(row2, col1 - 1)
                        + prefixSum(row1 - 1, col1 - 1);
    }

    /*
     * Main method for testing.
     */
    public static void main(String[] args) {

        /*
         * Example matrix.
         */
        int[][] matrix = {
                {1, 2, 3},
                {4, 5, 6},
                {7, 8, 9}
        };

        /*
         * Build 2D Fenwick Tree.
         */
        FenWickTreeForPrefixSum2D ft = new FenWickTreeForPrefixSum2D(matrix);

        /*
         * Test prefix sums.
         */
        System.out.println(ft.prefixSum(0, 0));
        // 1

        System.out.println(ft.prefixSum(1, 1));
        // 1 + 2 + 4 + 5 = 12

        System.out.println(ft.prefixSum(2, 2));
        // Sum of entire matrix = 45

        /*
         * Test rectangle queries.
         */
        System.out.println(ft.rangeSum(0, 0, 1, 1));
        // 1 + 2 + 4 + 5 = 12

        System.out.println(ft.rangeSum(1, 1, 2, 2));
        // 5 + 6 + 8 + 9 = 28

        /*
         * Update one cell.
         *
         * Change matrix[2][2]:
         *
         * 9 -> 20
         */
        ft.update(2, 2, 20);

        /*
         * Query again after update.
         */
        System.out.println(ft.prefixSum(2, 2));
        // Entire matrix sum becomes 56

        System.out.println(ft.rangeSum(1, 1, 2, 2));
        // 5 + 6 + 8 + 20 = 39
    }
}

