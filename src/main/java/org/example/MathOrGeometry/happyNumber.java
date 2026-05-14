package org.example.MathOrGeometry;

/*
Write an algorithm to determine if a number n is happy.

A happy number is a number defined by the following process:

Starting with any positive integer, replace the number by the sum of the squares of its digits.
Repeat the process until the number equals 1 (where it will stay),
or it loops endlessly in a cycle which does not include 1.
Those numbers for which this process ends in 1 are happy.
Return true if n is a happy number, and false if not.
 */

import java.util.HashSet;
import java.util.Set;

public class happyNumber {
/*
Take a number → square each digit → add them up → repeat
Example: n = 19

Step 1:  1² + 9²  =  1 + 81  =  82
Step 2:  8² + 2²  =  64 + 4  =  68
Step 3:  6² + 8²  =  36 + 64 =  100
Step 4:  1² + 0² + 0²  =  1 + 0 + 0  =  1   ✓ HAPPY!
Example: n = 2

Step 1:  2²        =  4
Step 2:  4²        =  16
Step 3:  1² + 6²   =  37
Step 4:  3² + 7²   =  58
Step 5:  5² + 8²   =  89
Step 6:  8² + 9²   =  145
Step 7:  1² + 4² + 5²  =  42
Step 8:  4² + 2²   =  20
Step 9:  2² + 0²   =  4    ← SEEN BEFORE! cycle detected → NOT HAPPY

The Key Insight — Cycle Detection
There are only two outcomes:
Outcome 1: number reaches 1        → HAPPY   ✓
Outcome 2: number enters a cycle   → NOT HAPPY ✗


The Key Insight — Cycle Detection
There are only two outcomes:
Outcome 1: number reaches 1        → HAPPY   ✓
Outcome 2: number enters a cycle   → NOT HAPPY ✗
For unhappy numbers, they ALWAYS get trapped in this cycle:
4 → 16 → 37 → 58 → 89 → 145 → 42 → 20 → 4 → ...
So we need to detect if we ever visit the same number twice.

Two Approaches
Approach 1 — HashSet (detect repeated numbers)
Store every number seen. If we see it again → cycle → not happy.
Approach 2 — Floyd's Cycle Detection (Fast & Slow pointers)
Same idea as detecting a cycle in a linked list. No extra space needed.

Approach 1 — HashSet Walkthrough (n = 19)
seen = {}

Step 1: 19  → not in seen → add 19 → seen={19}  → next = 1²+9² = 82
Step 2: 82  → not in seen → add 82 → seen={19,82} → next = 8²+2² = 68
Step 3: 68  → not in seen → add 68 → seen={19,82,68} → next = 6²+8² = 100
Step 4: 100 → not in seen → add 100 → seen={...100} → next = 1²+0²+0² = 1
Step 5: n == 1 → return TRUE ✓



Approach 1 — HashSet Walkthrough (n = 2)
seen = {}

Step 1: 2   → next = 4
Step 2: 4   → next = 16
Step 3: 16  → next = 37
Step 4: 37  → next = 58
Step 5: 58  → next = 89
Step 6: 89  → next = 145
Step 7: 145 → next = 42
Step 8: 42  → next = 20
Step 9: 20  → next = 4
Step 10: 4  → ALREADY IN seen! → return FALSE ✗



Approach 2 — Floyd's Cycle Detection Walkthrough (n = 2)
slow moves 1 step at a time
fast moves 2 steps at a time

Start: slow = 2,  fast = 2

Round 1: slow = getNext(2)        = 4
         fast = getNext(getNext(2)) = getNext(4) = 16

Round 2: slow = getNext(4)        = 16
         fast = getNext(getNext(16)) = getNext(37) = 58

Round 3: slow = getNext(16)       = 37
         fast = getNext(getNext(58)) = getNext(89) = 145

Round 4: slow = getNext(37)       = 58
         fast = getNext(getNext(145)) = getNext(42) = 20

Round 5: slow = getNext(58)       = 89
         fast = getNext(getNext(20)) = getNext(4) = 16

Round 6: slow = getNext(89)       = 145
         fast = getNext(getNext(16)) = getNext(37) = 58

Round 7: slow = getNext(145)      = 42
         fast = getNext(getNext(58)) = getNext(89) = 145

Round 8: slow = getNext(42)       = 20
         fast = getNext(getNext(145)) = getNext(42) = 20

slow == fast == 20  → cycle detected!
20 != 1 → return FALSE ✗
 */


    // ── Helper: compute sum of squares of digits ──────────────────
    // Example: 19 → 1² + 9² = 1 + 81 = 82
    private static int getNext(int n) {
        int sumOfSquares = 0;
        while (n > 0) {
            int digit = n % 10;          // extract last digit
            sumOfSquares += digit * digit; // square it and add
            n = n / 10;                  // remove last digit
        }
        return sumOfSquares;
    }

    // ── Approach 1: HashSet ───────────────────────────────────────
    // Time: O(log n)   Space: O(log n)
    public static boolean isHappyHashSet(int n) {
        Set<Integer> seen = new HashSet<>();

        while (n != 1) {
            if (seen.contains(n)) {
                return false;    // cycle detected → not happy
            }
            seen.add(n);         // mark current number as seen
            n = getNext(n);      // move to next number
        }
        return true;             // reached 1 → happy!
    }

    // ── Approach 2: Floyd's Cycle Detection ───────────────────────
    // Time: O(log n)   Space: O(1) — no extra space!
    public static boolean isHappyFloyd(int n) {
        int slow = n;
        int fast = getNext(n);   // fast starts one step ahead

        // keep going until fast reaches 1 or slow meets fast
        while (fast != 1 && slow != fast) {
            slow = getNext(slow);           // move 1 step
            fast = getNext(getNext(fast));  // move 2 steps
        }

        return fast == 1;   // if fast hit 1 → happy, else cycle
    }

    // ── Helper: show the full sequence ───────────────────────────
    public static void showSequence(int n) {
        System.out.print("  Sequence: " + n);
        Set<Integer> seen = new HashSet<>();
        int current = n;
        while (current != 1 && !seen.contains(current)) {
            seen.add(current);
            current = getNext(current);
            System.out.print(" → " + current);
        }
        System.out.println(current == 1 ? " ✓" : " (cycle!)");
    }

    public static void main(String[] args) {

        // ── Test cases ────────────────────────────────────────────
        int[] testCases = {19, 1, 2, 7, 4, 100, 116};

        System.out.println("====== Happy Number Tests ======\n");

        for (int n : testCases) {
            boolean hashSetResult = isHappyHashSet(n);
            boolean floydResult = isHappyFloyd(n);

            System.out.println("n = " + n);
            showSequence(n);
            System.out.println("  HashSet result : " + hashSetResult);
            System.out.println("  Floyd   result : " + floydResult);
            System.out.println();
        }
    }
}

