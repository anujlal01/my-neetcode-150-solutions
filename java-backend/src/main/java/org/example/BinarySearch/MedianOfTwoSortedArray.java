package org.example.BinarySearch;

/**
 * Given two sorted arrays nums1 and nums2 of size m and n respectively,
 * return the median of the two sorted arrays.
 *
 * The overall run time complexity should be O(log (m+n)).
 *
 * Example 1:
 *
 * Input: nums1 = [1,3], nums2 = [2]
 * Output: 2.00000
 * Explanation: merged array = [1,2,3] and median is 2.
 * Example 2:
 *
 * Input: nums1 = [1,2], nums2 = [3,4]
 * Output: 2.50000
 * Explanation: merged array = [1,2,3,4] and median is (2 + 3) / 2 = 2.5.
 */
public class MedianOfTwoSortedArray {

    /*
    Instead of merging arrays, we try to:

Split the two arrays into a left half and right half such that:
Left half has (m+n+1)/2 elements
Right half has the rest
And:
max(left half) ≤ min(right half)

Then:
If total length is odd → median = max(left)
If even → median = (max(left) + min(right)) / 2

we split such that
instead of merging, we cut:

A:  [...... | ......]
          i

B:  [...... | ......]
          j

Now:
Left side contains:
A[0 .. i-1] + B[0 .. j-1]
Right side contains:
A[i .. end] + B[j .. end]

and
 i + j = (m + n + 1) / 2

 Every element on LEFT ≤ every element on RIGHT

But we don’t check all elements — we only check boundaries:
Left side max elements:
A[i-1], B[j-1]
Right side min elements:
A[i], B[j]

max of left half = max(A[i-1], B[j-1])
min of right half = min(A[i], B[j])

So correctness reduces to:

CONDITION 1:
A[i-1] ≤ B[j]
Meaning:
biggest left element of A is ≤ smallest right element of B

CONDITION 2:
B[j-1] ≤ A[i]
Meaning:
biggest left element of B is ≤ smallest right element of A



How we decide binary search direction

We try to fix partition by moving i.
Case 1: A[i-1] > B[j]
A left side too big
Meaning:
we took too many large elements from A into left side
👉 Fix:
move i left

Case 2: B[j-1] > A[i]
B left side too big
Meaning:
we need more elements from A in left side
👉 Fix:
move i right

summary
We choose i, then derive j.
Then check:
A[i-1] ≤ B[j]
B[j-1] ≤ A[i]

If not:
If A[i-1] > B[j] → move left
Else → move right

Side-by-Side Summary
            MergeTwo            PointerBinary               Search
Time        O(m+n)              O(m+n)                      O(log(min(m,n)))
Space       O(m+n)              O(1)                         O(1)



walk through with example

#iteration 1
nums1 = [1, 2, 3, 4]    m = 4
nums2 = [5, 6, 7, 8]    n = 4

halfLen = (4 + 4 + 1) / 2 = 4

lo = 0,  hi = 4

i = (0 + 4) / 2 = 2
j = 4 - 2 = 2

nums1:  [1, 2, | 3, 4]
              i=2
nums2:  [5, 6, | 7, 8]
              j=2

A[i-1] = 2    A[i] = 3
B[j-1] = 6    B[j] = 7

Check: A[i-1] ≤ B[j]  →  2 ≤ 7  ✅
Check: B[j-1] ≤ A[i]  →  6 ≤ 3  ❌

B left side is too big.
We took too few elements from nums1 into left.
→ Move i RIGHT
lo = i + 1 = 3

#iteration 2
i = (3 + 4) / 2 = 3
j = 4 - 3 = 1

nums1:  [1, 2, 3, | 4]
                 i=3
nums2:  [5, | 6, 7, 8]
           j=1

A[i-1] = 3    A[i] = 4
B[j-1] = 5    B[j] = 6

Check: A[i-1] ≤ B[j]  →  3 ≤ 6  ✅
Check: B[j-1] ≤ A[i]  →  5 ≤ 4  ❌

Still B left side too big.
→ Move i RIGHT again
lo = i + 1 = 4

#iteration 3
i = (4 + 4) / 2 = 4
j = 4 - 4 = 0

nums1:  [1, 2, 3, 4, |]
                     i=4   (all of nums1 is on left)
nums2:  [| 5, 6, 7, 8]
         j=0              (none of nums2 is on left)

A[i-1] = 4    A[i] = +∞  (i is at end, nothing on right)
B[j-1] = -∞  (j is at start, nothing on left)
B[j]   = 5

Check: A[i-1] ≤ B[j]  →  4 ≤ 5   ✅
Check: B[j-1] ≤ A[i]  →  -∞ ≤ +∞  ✅

Valid partition!

maxLeft  = max(A[i-1], B[j-1]) = max(4, -∞) = 4
minRight = min(A[i],   B[j])   = min(+∞, 5) = 5

total is even → median = (4 + 5) / 2 = 4.5  ✅







     */

    public double findMedianSortedArrays(int[] A, int[] B) {
        if (A.length > B.length) return findMedianSortedArrays(B, A);

        int m = A.length, n = B.length;
        int low = 0, high = m;

        while (low <= high) {

            /**
             * A: [ A-left | A-right ]
             *          i
             *
             * B: [ B-left | B-right ]
             *          j
             *
             * And we enforce:
             *
             * |A-left| + |B-left| = (m + n + 1) / 2
             * Because we must enforce:
             *
             * Total elements in LEFT = (m + n + 1) / 2
             *
             * So:
             *
             * i + j = (m + n + 1) / 2
             */
            int i = (low + high) / 2;
            int j = (m + n + 1) / 2 - i;


            /**
             * At the cut, we often access:
             *
             * A[i-1], A[i], B[j-1], B[j]
             *
             * But what if:
             *
             * i = 0 → no left side in A
             * i = m → no right side in A
             * (similarly for B)
             *
             * So we need a safe way to handle “out of bounds”.
             *
             * 🧠 Solution: sentinel values
             *
             * We pretend:
             *
             * -∞ (MIN_VALUE) = nothing on left
             * +∞ (MAX_VALUE) = nothing on right
             *
             * This lets us treat all cases uniformly.
             *
             * Aleft  = max of left side of A
             * Aright = min of right side of A
             *
             * Bleft  = max of left side of B
             * Bright = min of right side of B
             */

            int Aleft = (i == 0) ? Integer.MIN_VALUE : A[i - 1];
            int Aright = (i == m) ? Integer.MAX_VALUE : A[i];

            int Bleft = (j == 0) ? Integer.MIN_VALUE : B[j - 1];
            int Bright = (j == n) ? Integer.MAX_VALUE : B[j];

            /**
             * Aleft <= Bright    Meaning:
             *  max(left of A) ≤ min(right of B)
             *
             *  Bleft <= Aright  Meaning:
             * max(left of B) ≤ min(right of A)
             *
             * when these condiion met we got right partion
             */
            if (Aleft <= Bright && Bleft <= Aright) {
                if ((m + n) % 2 == 0) {
                    /*
                    if ((m + n) % 2 == 0) We have: Left side | Right side equal size
                        So median is average of: max(left) and min(right)
                     */
                    return (Math.max(Aleft, Bleft) + Math.min(Aright, Bright)) / 2.0;
                } else {
                    //odd total length
                    return Math.max(Aleft, Bleft);
                }
            }
            else if (Aleft > Bright) {
                /*
                A’s left side is too big  Graphically:
                A-left element > B-right element,   cut in A is too far RIGHT
                 */
                high = i - 1;
            }
            else {
                /**
                 * B-left > A-right
                 * So:
                 * we didn’t take enough from A into left side
                 * need to move cut RIGHT
                 */
                low = i + 1;
            }
        }

        return 0;
    }
}
