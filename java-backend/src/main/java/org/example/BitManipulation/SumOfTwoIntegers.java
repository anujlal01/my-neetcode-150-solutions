package org.example.BitManipulation;

/*
Given two integers a and b, return the sum of the two integers without using the operators + and -.

Example 1:

Input: a = 1, b = 2
Output: 3

Example 2:
Input: a = 2, b = 3
Output: 5
 */
public class SumOfTwoIntegers {

    /*
    algo
    Normal addition:

  0  (carry)
  01
+ 10
----
  11

Another example:

  1  (carry)
  11
+ 01
----
 100

Main Formula
Sum without carry
a ^ b
Carry
(a & b) << 1

Then repeat until carry becomes 0.

Full Algorithm
While carry exists:
    Compute carry
    Compute partial sum
    Move carry into next position
    Repeat

    Examplew walk through

    Walk Through Example 1
a = 1
b = 2

Binary:
a = 01
b = 10

Iteration 1
Sum without carry
01 ^ 10 = 11
which is:
3

Carry
01 & 10 = 00
Shift left:
00 << 1 = 00

No carry.
Done.

Result:
3


Walk Through Example 2
a = 2
b = 3

Binary:
a = 10
b = 11

Expected answer:
101 = 5


Iteration 1
Sum without carry
10 ^ 11 = 01
Carry
10 & 11 = 10

Shift left:
10 << 1 = 100

Now:
a = 01
b = 100

Iteration 2
Sum without carry
001 ^ 100 = 101
Carry
001 & 100 = 000

No carry.
Done.

Answer:
101 = 5

     */


    /*
     * Function to add two integers
     * without using + or - operators.
     */
    public static int getSum(int a, int b) {

        /*
         * Continue until there is no carry left.
         */
        while (b != 0) {

            /*
             * AND finds positions where both bits are 1.
             *
             * Those positions generate carry.
             */
            int carry = (a & b) << 1;

            /*
             * XOR adds bits without carry.
             *
             * Example:
             * 1 ^ 1 = 0
             * 1 ^ 0 = 1
             * 0 ^ 1 = 1
             */
            a = a ^ b;

            /*
             * Carry must now be added
             * in the next iteration.
             */
            b = carry;
        }

        /*
         * Final result stored in a.
         */
        return a;
    }

    public static void main(String[] args) {

        /*
         * Example 1
         */
        int a1 = 1;
        int b1 = 2;

        System.out.println("Example 1");
        System.out.println("a = " + a1 + ", b = " + b1);

        int result1 = getSum(a1, b1);

        System.out.println("Sum = " + result1);

        System.out.println();

        /*
         * Example 2
         */
        int a2 = 2;
        int b2 = 3;

        System.out.println("Example 2");
        System.out.println("a = " + a2 + ", b = " + b2);

        int result2 = getSum(a2, b2);

        System.out.println("Sum = " + result2);

        System.out.println();

        /*
         * Extra Example
         */
        int a3 = 7;
        int b3 = 8;

        System.out.println("Example 3");
        System.out.println("a = " + a3 + ", b = " + b3);

        int result3 = getSum(a3, b3);

        System.out.println("Sum = " + result3);
    }
}

