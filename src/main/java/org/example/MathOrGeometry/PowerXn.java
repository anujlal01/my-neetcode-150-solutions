package org.example.MathOrGeometry;

/*
mplement pow(x, n), which calculates x raised to the power n (i.e., xn).

Example 1:

Input: x = 2.00000, n = 10
Output: 1024.00000
Example 2:

Input: x = 2.10000, n = 3
Output: 9.26100
 */
public class PowerXn {

    /*
    Key Insight — Split the problem in half each time:
If n is EVEN:
   x^n  =  x^(n/2)  ×  x^(n/2)

If n is ODD:
   x^n  =  x^(n/2)  ×  x^(n/2)  ×  x

Example:
   2^10  =  2^5  ×  2^5
   2^5   =  2^2  ×  2^2  ×  2
   2^2   =  2^1  ×  2^1
   2^1   =  2^0  ×  2^0  ×  2
   2^0   =  1

   Handling Negative n
x^(-n)  =  1 / x^n


     */


    public static double myPow(double x, int n) {

        // ── Convert n to long to handle MIN_INT edge case ─────────
        // If n = Integer.MIN_VALUE = -2147483648
        // then -n = 2147483648 which OVERFLOWS int!
        // long can hold this safely
        long N = n;

        // ── Handle negative power ──────────────────────────────────
        if (N < 0) {
            x = 1.0 / x;    // flip x to its reciprocal
            N = -N;          // make power positive
        }

        return fastPow(x, N);
    }

    // ── Recursive Fast Power ──────────────────────────────────────
    private static double fastPow(double x, long n) {

        // ── Base case: anything to power 0 = 1 ────────────────────
        if (n == 0) {
            return 1.0;
        }

        // ── Recursive case: compute half ───────────────────────────
        double half = fastPow(x, n / 2);    // solve smaller problem

        // ── Even power: x^n = x^(n/2) × x^(n/2) ──────────────────
        if (n % 2 == 0) {
            return half * half;
        }
        // ── Odd power:  x^n = x^(n/2) × x^(n/2) × x ──────────────
        else {
            return half * half * x;
        }
    }

    public static void main(String[] args) {

        // ── Test 1: basic positive power ──────────────────────────
        System.out.println("===== Test 1: pow(2, 10) =====");
        System.out.printf("Output: %.5f%n", myPow(2.00000, 10));
        // Expected: 1024.00000
        System.out.println();

        // ── Test 2: decimal base ──────────────────────────────────
        System.out.println("===== Test 2: pow(2.1, 3) =====");
        System.out.printf("Output: %.5f%n", myPow(2.10000, 3));
        // Expected: 9.26100
        System.out.println();

        // ── Test 3: negative power ────────────────────────────────
        System.out.println("===== Test 3: pow(2, -2) =====");
        System.out.printf("Output: %.5f%n", myPow(2.00000, -2));
        // Expected: 0.25000
        System.out.println();

        // ── Test 4: power of 0 ────────────────────────────────────
        System.out.println("===== Test 4: pow(5, 0) =====");
        System.out.printf("Output: %.5f%n", myPow(5.00000, 0));
        // Expected: 1.00000
        System.out.println();

        // ── Test 5: base 1 ────────────────────────────────────────
        System.out.println("===== Test 5: pow(1, 999) =====");
        System.out.printf("Output: %.5f%n", myPow(1.00000, 999));
        // Expected: 1.00000
        System.out.println();

        // ── Test 6: negative base ─────────────────────────────────
        System.out.println("===== Test 6: pow(-2, 3) =====");
        System.out.printf("Output: %.5f%n", myPow(-2.00000, 3));
        // Expected: -8.00000
        System.out.println();

        // ── Test 7: MIN_INT edge case ─────────────────────────────
        System.out.println("===== Test 7: pow(2, MIN_INT) =====");
        System.out.printf("Output: %.10f%n", myPow(2.00000, Integer.MIN_VALUE));
        // Expected: extremely small number close to 0
        System.out.println();

        // ── Test 8: large power ───────────────────────────────────
        System.out.println("===== Test 8: pow(2, 20) =====");
        System.out.printf("Output: %.5f%n", myPow(2.00000, 20));
        // Expected: 1048576.00000
    }
}


