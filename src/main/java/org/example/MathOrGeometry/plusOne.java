package org.example.MathOrGeometry;
/*
You are given a large integer represented as an integer array digits, where each digits[i] is the ith digit of the integer. The digits are ordered from most significant to least significant in left-to-right order. The large integer does not contain any leading 0's.

Increment the large integer by one and return the resulting array of digits.

Example 1:

Input: digits = [1,2,3]
Output: [1,2,4]
Explanation: The array represents the integer 123.
Incrementing by one gives 123 + 1 = 124.
Thus, the result should be [1,2,4].
Example 2:

Input: digits = [4,3,2,1]
Output: [4,3,2,2]
Explanation: The array represents the integer 4321.
Incrementing by one gives 4321 + 1 = 4322.
Thus, the result should be [4,3,2,2].
Example 3:

Input: digits = [9]
Output: [1,0]
Explanation: The array represents the integer 9.
Incrementing by one gives 9 + 1 = 10.
Thus, the result should be [1,0].

 */

import java.util.Arrays;

public class plusOne {

    /*
    Understanding the Problem
digits array    represents    after +1
[1, 2, 3]    →    123      →   124    → [1, 2, 4]
[4, 3, 2, 1] →   4321      →  4322    → [4, 3, 2, 2]
[9]          →      9      →    10    → [1, 0]
[9, 9, 9]    →    999      →  1000    → [1, 0, 0, 0]




Case 1: [1, 2, 3]
Start at index 2 → digit = 3
3 != 9 → just add 1 → digit becomes 4
Array: [1, 2, 4]  ✓


Case 2: [1, 2, 9]
Start at index 2 → digit = 9
9 == 9 → set to 0, move left → [1, 2, 0]  i=1
digit = 2
2 != 9 → just add 1 → digit becomes 3
Array: [1, 3, 0]  ✓


Case 3: [1, 9, 9]
Start at index 2 → digit = 9
9 == 9 → set to 0, move left → [1, 9, 0]  i=1
digit = 9
9 == 9 → set to 0, move left → [1, 0, 0]  i=0
digit = 1
1 != 9 → just add 1 → digit becomes 2
Array: [2, 0, 0]  ✓


Case 4: [9, 9, 9]
Start at index 2 → digit = 9
9 == 9 → set to 0, move left → [9, 9, 0]  i=1
digit = 9
9 == 9 → set to 0, move left → [9, 0, 0]  i=0
digit = 9
9 == 9 → set to 0, move left → [0, 0, 0]  i=-1

i == -1 → went past the beginning!
All digits were 9 → create new array of size 4
new array: [1, 0, 0, 0]
     */


    public static int[] AddPlusOne(int[] digits) {
        int n = digits.length;

        // ── Start from the rightmost digit ────────────────────────
        for (int i = n - 1; i >= 0; i--) {

            // ── Case 1: digit is less than 9 ──────────────────────
            // Simply add 1, no carry needed, return immediately
            if (digits[i] < 9) {
                digits[i] += 1;
                return digits;
            }

            // ── Case 2: digit is 9 ────────────────────────────────
            // 9 + 1 = 10 → write 0, carry 1 to next left digit. we dont carry explicitly, we are just
            // explictly put 0 for that digit and move to next digit
            digits[i] = 0;
            // loop continues leftward automatically
        }

        //you come here only if there is no return in whil loop above.
        //if it is here that mean all digits are 9
        // ── Case 3: all digits were 9 ─────────────────────────────
        // e.g. [9,9,9] → [0,0,0] after loop → need [1,0,0,0]
        // Create new array of size n+1 (all zeros by default in Java)
        int[] result = new int[n + 1];
        result[0] = 1;    // set first digit to 1, rest stay 0
        return result;
    }

    public static void main(String[] args) {

        // ── Test 1: simple case ───────────────────────────────────
        System.out.println("===== Test 1: [1,2,3] =====");
        int[] digits1 = {1, 2, 3};
        System.out.println("Input:  " + Arrays.toString(digits1));
        System.out.println("Output: " + Arrays.toString(AddPlusOne(digits1)));
        // Expected: [1,2,4]
        System.out.println();

        // ── Test 2: simple case ───────────────────────────────────
        System.out.println("===== Test 2: [4,3,2,1] =====");
        int[] digits2 = {4, 3, 2, 1};
        System.out.println("Input:  " + Arrays.toString(digits2));
        System.out.println("Output: " + Arrays.toString(AddPlusOne(digits2)));
        // Expected: [4,3,2,2]
        System.out.println();

        // ── Test 3: single 9 ──────────────────────────────────────
        System.out.println("===== Test 3: [9] =====");
        int[] digits3 = {9};
        System.out.println("Input:  " + Arrays.toString(digits3));
        System.out.println("Output: " + Arrays.toString(AddPlusOne(digits3)));
        // Expected: [1,0]
        System.out.println();

        // ── Test 4: trailing 9 ────────────────────────────────────
        System.out.println("===== Test 4: [1,2,9] =====");
        int[] digits4 = {1, 2, 9};
        System.out.println("Input:  " + Arrays.toString(digits4));
        System.out.println("Output: " + Arrays.toString(AddPlusOne(digits4)));
        // Expected: [1,3,0]
        System.out.println();

        // ── Test 5: multiple trailing 9s ──────────────────────────
        System.out.println("===== Test 5: [1,9,9] =====");
        int[] digits5 = {1, 9, 9};
        System.out.println("Input:  " + Arrays.toString(digits5));
        System.out.println("Output: " + Arrays.toString(AddPlusOne(digits5)));
        // Expected: [2,0,0]
        System.out.println();

        // ── Test 6: all 9s ────────────────────────────────────────
        System.out.println("===== Test 6: [9,9,9] =====");
        int[] digits6 = {9, 9, 9};
        System.out.println("Input:  " + Arrays.toString(digits6));
        System.out.println("Output: " + Arrays.toString(AddPlusOne(digits6)));
        // Expected: [1,0,0,0]
        System.out.println();

        // ── Test 7: single digit ──────────────────────────────────
        System.out.println("===== Test 7: [5] =====");
        int[] digits7 = {5};
        System.out.println("Input:  " + Arrays.toString(digits7));
        System.out.println("Output: " + Arrays.toString(AddPlusOne(digits7)));
        // Expected: [6]
    }

}
