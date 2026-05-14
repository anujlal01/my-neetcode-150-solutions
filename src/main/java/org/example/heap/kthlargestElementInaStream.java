package org.example.heap;

/*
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

import java.util.PriorityQueue;

public class kthlargestElementInaStream {

    /*
    You don’t need all elements sorted — you only need the top k largest elements at any time.

Core Insight

Maintain a min-heap of size k:

The heap stores the k largest elements seen so far
The root (top) of the heap is the kth largest element
Why min-heap?

Because:

The smallest element in the heap = kth largest overall
Anything smaller than that is irrelevant
Algorithm
Constructor
Initialize a min-heap
Add all elements from nums
If heap size exceeds k, remove the smallest
add(val)
Add val to heap
If heap size > k → remove smallest
Return heap.peek()
     */


    private PriorityQueue<Integer> minHeap;
    private int k;

    public kthlargestElementInaStream(int k, int[] nums) {
        this.k = k;
        this.minHeap = new PriorityQueue<>();

        for (int num : nums) {
            add(num); // reuse logic
        }
    }

    public int add(int val) {
        if (minHeap.size() < k) {
            minHeap.offer(val);
        } else if (val > minHeap.peek()) {
            minHeap.poll();        // remove kth largest
            minHeap.offer(val);    // insert new candidate
        }
        // else: ignore val

        return minHeap.peek();
    }

public static void main(String[] args) {
    int k = 3;
    int[] nums = {4, 5, 8, 2};

    kthlargestElementInaStream kthLargest = new kthlargestElementInaStream(k, nums);

    System.out.println(kthLargest.add(3));   // 4
    System.out.println(kthLargest.add(5));   // 5
    System.out.println(kthLargest.add(10));  // 5
    System.out.println(kthLargest.add(9));   // 8
    System.out.println(kthLargest.add(4));   // 8
}
}


