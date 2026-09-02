package org.example.miscDSA;

/*
A Segment Tree is a tree-based data structure used for efficient range queries and range updates on an array.

It is commonly used when:

You need repeated queries on subarrays
The array changes over time (updates happen)
Brute force would be too slow

Typical operations:

Range Sum Query
Range Minimum/Maximum Query
Range GCD Query
Range XOR Query
Range Updates (with lazy propagation)

Core Idea
The tree divides an array into segments. Each node stores information about a subarray (segment)
of the original array. The root covers the entire array, and each leaf represents a single element.
For an array of size n:

Root node → covers index [0, n-1]
Left child → covers [0, mid]
Right child → covers [mid+1, n-1]
Leaf nodes → single elements

Structure
Array: [2, 4, 3, 1, 6, 7, 2, 5]

                   [0-7] sum=30
                /              \
          [0-3] sum=10       [4-7] sum=20
          /       \           /        \
      [0-1]=6  [2-3]=4   [4-5]=13   [6-7]=7
      /   \    /    \    /    \     /    \
     2    4   3     1  6      7   2      5


     For sum:   parent = left + right
     For min: parent = min(left, right)
 */
public class SegmentTree {

    /*
    Build Walkthroughq

Array:[2,1,5,3]
Build root: [0,3]
Split:[0,1]  [2,3]
Split again:[0],[1],[2],[3]
Leaf values:2,1,5,3

Now compute upward:
[0,1] = 2+1 = 3
[2,3] = 5+3 = 8
[0,3] = 3+8 = 11

we store thsi tree in array

Key Idea: Segment Tree is a Binary Tree Stored in an Array
Instead of using pointers, we flatten the tree into an array:
Index:   1   2   3   4   5   6   7
Node:   root L1  R1 L2  R2 L3  R3
So each node has a fixed relationship with its children.
2. Where the Formula Comes From
For a node stored at index node:
Left child → 2 * node
Right child → 2 * node + 1
     */

    /*
     * Original input array.
     * We keep a copy so updates can also modify it.
     */
    private int[] nums;

    /*
     * Segment tree array.
     *
     * Size is usually allocated as 4 * n
     * to safely fit the complete tree structure.
     */
    private int[] tree;

    /*
     * Size of input array.
     */
    private int n;

    /*
     * Constructor.
     *
     * Builds the segment tree from input array.
     */
    public SegmentTree(int[] nums) {

        this.nums = nums;
        this.n = nums.length;

        /*
         * Allocate memory for segment tree.
         */
        this.tree = new int[4 * n];

        /*
         * Build the tree starting from:
         *
         * node = 1       -> root node
         * start = 0      -> beginning of array
         * end = n - 1    -> end of array
         */
        buildTree(1, 0, n - 1);
    }

    /*
     * Recursively builds the segment tree.
     *
     * Parameters:
     * node  -> current tree node index
     * start -> start index of current segment
     * end   -> end index of current segment
     */
    private void buildTree(int node, int start, int end) {

        /*
         * Base case:
         *
         * If start == end,
         * this segment contains only one element.
         *
         * This becomes a leaf node.
         */
        if (start == end) {

            tree[node] = nums[start];
            return;
        }

        /*
         * Divide current segment into two halves.
         */
        int mid = start + (end - start) / 2;

        /*
         * Left child index.
         */
        int leftChild = 2 * node;

        /*
         * Right child index.
         */
        int rightChild = 2 * node + 1;

        /*
         * Recursively build left subtree.
         */
        buildTree(leftChild, start, mid);

        /*
         * Recursively build right subtree.
         */
        buildTree(rightChild, mid + 1, end);

        /*
         * Combine results from left and right child.
         *
         * Since this is a SUM segment tree:
         *
         * parent = left + right
         */
        tree[node] = tree[leftChild] + tree[rightChild];
    }

    /*
     * Public method for range sum query.
     *
     * Returns sum from index left to right inclusive.
     */
    public int rangeSum(int left, int right) {

        return query(1, 0, n - 1, left, right);
    }

    /*
     * Recursive query function.
     *
     * Parameters:
     *
     * node       -> current tree node
     * start/end  -> range represented by current node
     * left/right -> query range
     */
    private int query(int node, int start, int end, int left, int right) {

        /*
         * CASE 1: No overlap
         *
         * Current segment completely outside query range.
         *
         * Example:
         * segment = [0,1]
         * query   = [3,5]
         *
         * Return 0 because this is a SUM tree.
         */
        if (end < left || start > right) {
            return 0;
        }

        /*
         * CASE 2: Complete overlap
         *
         * Current segment completely inside query range.
         *
         * Example:
         * segment = [2,3]
         * query   = [1,5]
         *
         * Use precomputed value directly.
         */
        if (left <= start && end <= right) {
            return tree[node];
        }

        /*
         * CASE 3: Partial overlap
         *
         * Need to explore both children.
         */
        int mid = start + (end - start) / 2;

        int leftChild = 2 * node;
        int rightChild = 2 * node + 1;

        /*
         * Query left subtree.
         */
        int leftSum = query(leftChild, start, mid, left, right);

        /*
         * Query right subtree.
         */
        int rightSum = query(rightChild, mid + 1, end, left, right);

        /*
         * Combine both results.
         */
        return leftSum + rightSum;
    }

    /*
     * Public method for point update.
     *
     * Updates nums[index] = value
     */
    public void update(int index, int value) {

        /*
         * Update original array as well.
         */
        nums[index] = value;

        /*
         * Start recursive update from root.
         */
        updateTree(1, 0, n - 1, index, value);
    }

    /*
     * Recursive update function.
     *
     * Parameters:
     *
     * node       -> current tree node
     * start/end  -> segment represented by current node
     * index      -> target index to update
     * value      -> new value
     */
    private void updateTree(int node, int start, int end, int index, int value) {

        /*
         * Base case:
         *
         * Reached leaf node corresponding to target index.
         */
        if (start == end) {

            tree[node] = value;
            return;
        }

        /*
         * Split current segment.
         */
        int mid = start + (end - start) / 2;

        int leftChild = 2 * node;
        int rightChild = 2 * node + 1;

        /*
         * Decide whether target index lies
         * in left half or right half.
         */
        if (index <= mid) {

            /*
             * Update left subtree.
             */
            updateTree(leftChild, start, mid, index, value);

        } else {

            /*
             * Update right subtree.
             */
            updateTree(rightChild, mid + 1, end, index, value);
        }

        /*
         * After child update,
         * recompute current node value.
         */
        tree[node] = tree[leftChild] + tree[rightChild];
    }

    /*
     * Main method for testing.
     */
    public static void main(String[] args) {

        /*
         * Example array.
         */
        int[] arr = {2, 1, 5, 3, 4};

        /*
         * Build segment tree.
         */
        SegmentTree segmentTree = new SegmentTree(arr);

        /*
         * Query range sums.
         */
        System.out.println(segmentTree.rangeSum(0, 2));
        // 2 + 1 + 5 = 8

        System.out.println(segmentTree.rangeSum(1, 3));
        // 1 + 5 + 3 = 9

        System.out.println(segmentTree.rangeSum(2, 4));
        // 5 + 3 + 4 = 12

        /*
         * Update index 2 from 5 -> 10
         */
        segmentTree.update(2, 10);

        /*
         * Query again after update.
         */
        System.out.println(segmentTree.rangeSum(0, 2));
        // 2 + 1 + 10 = 13

        System.out.println(segmentTree.rangeSum(1, 4));
        // 1 + 10 + 3 + 4 = 18
    }
}
