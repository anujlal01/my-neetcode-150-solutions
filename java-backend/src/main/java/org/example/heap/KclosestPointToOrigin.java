package org.example.heap;

/*
Given an array of points where points[i] = [xi, yi] represents a point on the X-Y plane and an integer k, return the k closest points to the origin (0, 0).

The distance between two points on the X-Y plane is the Euclidean distance (i.e., √(x1 - x2)2 + (y1 - y2)2).

You may return the answer in any order. The answer is guaranteed to be unique (except for the order that it is in).

Example 1:

Input: points = [[1,3],[-2,2]], k = 1
Output: [[-2,2]]
Explanation:
The distance between (1, 3) and the origin is sqrt(10).
The distance between (-2, 2) and the origin is sqrt(8).
Since sqrt(8) < sqrt(10), (-2, 2) is closer to the origin.
We only want the closest k = 1 points from the origin, so the answer is just [[-2,2]].
Example 2:

Input: points = [[3,3],[5,-1],[-2,4]], k = 2
Output: [[3,3],[-2,4]]
Explanation: The answer [[-2,4],[3,3]] would also be accepted.

 */

import java.util.*;

public class KclosestPointToOrigin {

    /**
     * Have a Max PriorityQueue based on euclidean distance
     * - add each point to PQ, if size > k then poll
     * - remaining points inside the PQ is the answer
     */
    /**
     * This is a classic Top-K problem, and the cleanest interview solution is a max-heap of size k.
     * <p>
     * Key idea:
     * <p>
     * Keep only the k closest points seen so far; eject the farthest when needed.
     * <p>
     * We avoid computing square roots since comparison is enough:
     * <p>
     * distance² = x² + y²
     * Intuition
     * We measure how far each point is from origin using squared distance
     * We maintain a heap of size k
     * The heap always stores the k closest points so far
     * The top of the heap is the farthest among those k
     */


    public int[][] kClosest(int[][] points, int k) {

        // Max heap based on distance from origin
        // We want to REMOVE farthest points, so we keep largest distance at top
        PriorityQueue<int[]> maxHeap = new PriorityQueue<>(
                (a, b) -> distance(b) - distance(a)
        );

        for (int[] point : points) {

            // Step 1: add current point into heap
            maxHeap.offer(point);

            // Step 2: if heap exceeds size k, remove farthest point
            if (maxHeap.size() > k) {
                maxHeap.poll();
            }
        }

        // Step 3: build result from heap
        int[][] result = new int[k][2];
        int i = 0;

        while (!maxHeap.isEmpty()) {
            result[i++] = maxHeap.poll();
        }

        return result;
    }

    // Helper: compute squared distance from origin
    private int distance(int[] p) {
        return p[0] * p[0] + p[1] * p[1];
    }
}

