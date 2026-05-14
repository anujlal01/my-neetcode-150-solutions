package org.example.BinarySearch;

/*
Koko loves to eat bananas. There are n piles of bananas, the ith pile has piles[i] bananas. The guards have gone and will come back in h hours.

Koko can decide her bananas-per-hour eating speed of k. Each hour, she chooses some pile of bananas and eats k bananas from that pile. If the pile has less than k bananas, she eats all of them instead and will not eat any more bananas during this hour.

Koko likes to eat slowly but still wants to finish eating all the bananas before the guards return.

Return the minimum integer k such that she can eat all the bananas within h hours.

Example 1:
Input: piles = [3,6,7,11], h = 8
Output: 4

Example 2:
Input: piles = [30,11,23,4,20], h = 5
Output: 30

Example 3:
Input: piles = [30,11,23,4,20], h = 6
Output: 23

 */
public class KokoEatingBanana {

    /*
    Step 1: Understand the constraint

For a fixed speed k, how many hours does Koko need?

For each pile:

hours needed = ceil(pile / k)

Total hours:

sum of ceil(pile / k) over all piles

We need:

total_hours ≤ h
Step 2: Why binary search works
If a speed k works (finishes within h hours), then any larger k will also work
If a speed k is too slow, any smaller k will also fail

So the answer space is monotonic, which is exactly what binary search needs.

Step 3: Search space
Minimum speed = 1
Maximum speed = max(piles)
(because eating faster than the largest pile doesn’t help)
Step 4: Algorithm

Binary search on k:
1. Pick mid = candidate speed
2. Compute total hours needed
3. If hours ≤ h → valid → try smaller k
4. Else → too slow → increase k


example
Walkthrough Example
piles = [3,6,7,11], h = 8

Search range:

k ∈ [1, 11]
Iteration 1:
k = 6

Hours:

ceil(3/6)=1
ceil(6/6)=1
ceil(7/6)=2
ceil(11/6)=2
Total = 6 (≤ 8) ✅

Valid → try smaller → right = 6

Iteration 2:
k = 3
Hours:
1 + 2 + 3 + 4 = 10 (> 8) ❌
Too slow → left = 4

teration 4:
k = 4
Hours:
1 + 2 + 2 + 3 = 8 (≤ 8) ✅
Valid → right = 4

Now left == right == 4 → answer = 4
     */

    public int minEatingSpeed(int[] piles, int h) {

        int min = 1;
        int max =0;

        // find max pile
        for (int pile : piles) {
            max = Math.max(max, pile);
        }

        while (min < max) {
            int mid = min + (max - min) / 2;

            if (canFinish(piles, h, mid)) {
                max = mid; // try smaller k
            } else {
                min = mid + 1; // need bigger k
            }
        }

        return min;
    }

    private boolean canFinish(int[] piles, int h, int k) {
        int hours = 0;

        for (int pile : piles) {
            hours += (pile + k - 1) / k; // ceil(pile / k)
        }

        return hours <= h;
    }
}
