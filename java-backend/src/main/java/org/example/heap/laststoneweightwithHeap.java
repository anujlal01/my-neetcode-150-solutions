package org.example.heap;

import java.util.PriorityQueue;
/*
*
Design a class to find the kth largest element in a stream. Note that it is the kth largest element
in the sorted order, not the kth distinct element.

Implement KthLargest class:

KthLargest(int k, int[] nums) Initializes the object with the integer k and the stream of integers nums.

int add(int val) Appends the integer val to the stream and returns the element representing
 the kth largest element in the stream.

 KthLargest kthLargest = new KthLargest(3, [4, 5, 8, 2]);
kthLargest.add(3);   // return 4   [4, 5, 8, 2, 3]
kthLargest.add(5);   // return 5   [4, 5, 8, 2, 3, 5]
kthLargest.add(10);  // return 5    [4, 5, 8, 2, 3, 5, 10]
kthLargest.add(9);   // return 8    [4, 5, 8, 2, 3, 5, 10,8 ]
kthLargest.add(4);   // return 8     [4, 5, 8, 2, 3, 5, 10, 8 ,8]


 */
public class laststoneweightwithHeap {


    public int lastStoneWeightII(int[] stones) {

        // Step 1: Use a max-heap to always pick the heaviest stones first
        PriorityQueue<Integer> maxHeap =
                new PriorityQueue<>((a, b) -> b - a);

        // Step 2: Add all stones into the heap
        for (int s : stones) {
            maxHeap.offer(s);
        }

        // Step 3: Simulate the smashing process
        while (maxHeap.size() > 1) {

            // Always take the two heaviest stones
            int first = maxHeap.poll();   // largest
            int second = maxHeap.poll();  // second largest

            // If they are not equal, push the difference back
            if (first != second) {
                int diff = first - second;
                maxHeap.offer(diff);
            }

            // If equal → both destroyed (nothing added back)
        }

        // Step 4: Result
        // Either one stone remains, or none
        return maxHeap.isEmpty() ? 0 : maxHeap.peek();
    }
}

