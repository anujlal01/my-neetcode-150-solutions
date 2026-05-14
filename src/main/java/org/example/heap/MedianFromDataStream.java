package org.example.heap;
/*
The median is the middle value in an ordered integer list. If the size of the list is even, there is no middle value and the median is the mean of the two middle values.

For example, for arr = [2,3,4], the median is 3. For example, for arr = [2,3], the median is (2 + 3) / 2 = 2.5. Implement the MedianFinder class:

MedianFinder() initializes the MedianFinder object. void addNum(int num) adds the integer num from the data stream to the data structure. double findMedian() returns the median of all elements so far. Answers within 10-5 of the actual answer will be accepted.

Example 1:

Input
["MedianFinder", "addNum", "addNum", "findMedian", "addNum", "findMedian"]
[[], [1], [2], [], [3], []]
Output
[null, null, null, 1.5, null, 2.0]

Explanation
MedianFinder medianFinder = new MedianFinder();
medianFinder.addNum(1);    // arr = [1]
medianFinder.addNum(2);    // arr = [1, 2]
medianFinder.findMedian(); // return 1.5 (i.e., (1 + 2) / 2)
medianFinder.addNum(3);    // arr[1, 2, 3]
medianFinder.findMedian(); // return 2.0
 */

import java.util.*;

public class MedianFromDataStream {
    /*

Maintain:
a. Max Heap (left) → stores the smaller half of numbers
b. Min Heap (right) → stores the larger half of numbers
Invariants:
left.size() == right.size() OR left.size() == right.size() + 1

All elements in left ≤ all elements in right

Heaps give:
O(log n) insertion
O(1) median lookup

Algorithm
a. addNum(num)
b. Add to maxHeap (left)
c. Move the largest element from left → right
d. If right.size() > left.size(), move smallest element back

     */
    /*  example walk through
    addNum(5)
addNum(2)
addNum(10)
addNum(1)
addNum(3)

We maintain:

left = max heap (smaller half)
right = min heap (larger half)
Step 1: addNum(5)

Insert into left

left = [5]
right = []

Rebalance step

Move top of left → right
left = []
right = [5]

Fix size

Move back since right > left
left = [5]
right = []

✅ Median = 5

Step 2: addNum(2)

Insert into left

left = [5, 2]   (max heap → top = 5)

Move largest from left → right

left = [2]
right = [5]

Sizes equal → OK

✅ Median = (2 + 5) / 2 = 3.5

Step 3: addNum(10)

Insert into left

left = [10, 2]

Move largest → right

left = [2]
right = [5, 10]

Fix size (right > left)

left = [5, 2]
right = [10]

✅ Median = 5

Step 4: addNum(1)

Insert into left

left = [5, 2, 1]

Move largest → right

left = [2, 1]
right = [5, 10]

Balanced

✅ Median = (2 + 5) / 2 = 3.5

Step 5: addNum(3)

Insert into left

left = [3, 1, 2]

Move largest → right

left = [2, 1]
right = [3, 10, 5]

Fix size

left = [3, 1, 2]
right = [5, 10]

✅ Median = 3

Final State Intuition
left  (max heap): [3, 2, 1]   → smaller half
right (min heap): [5, 10]     → larger half

All values in left ≤ all values in right, and size difference ≤ 1.
     */


    private PriorityQueue<Integer> left;  // max heap
    private PriorityQueue<Integer> right; // min heap

    public MedianFromDataStream() {
        left = new PriorityQueue<>(Collections.reverseOrder());
        right = new PriorityQueue<>();
    }

    public void addNum(int num) {
        // Step 1: add to max heap
        left.offer(num);

        // Step 2: balance ordering (largest of left -> right)
        right.offer(left.poll());

        // Step 3: ensure size constraint
        if (right.size() > left.size()) {
            left.offer(right.poll());
        }
    }

    public double findMedian() {
        if (left.size() == right.size()) {
            return (left.peek() + right.peek()) / 2.0;
        }
        return left.peek();
    }
}

