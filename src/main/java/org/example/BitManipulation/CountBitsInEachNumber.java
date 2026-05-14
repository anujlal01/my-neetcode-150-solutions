package org.example.BitManipulation;

/*
Given an integer n, return an array ans of length n + 1 such that for each i (0 <= i <= n), ans[i] is the number of 1's in the binary representation of i.

Example 1:

Input: n = 2
Output: [0,1,1]
Explanation:
0 --> 0
1 --> 1
2 --> 10
Example 2:

Input: n = 5
Output: [0,1,1,2,1,2]
Explanation:
0 --> 0
1 --> 1
2 --> 10
3 --> 11
4 --> 100
5 --> 101

 */

import java.util.Arrays;

public class CountBitsInEachNumber {

    /*
    Observation

Look at binary numbers:

Number	Binary	# of 1s
0	        0	    0
1	        1	    1
2	        10	    1
3	        11	    2
4	        100	    1
5	        101	    2
6	        110	    2
7	        111	    3

Notice something:
If we remove the last bit from a number, we already know the answer.

Example:
For 5,   Binary:101
Remove last bit:
10  -> 2

countBits(5) = countBits(2) + 1
countBits(6) => six is  110. remove last bit 11 ie 3
countBits(5) = countBits(3) + 0

so general formula is
ans[i] = ans[i >> 1] + (i & 1)

What does i >> 1 mean?

Right shift by 1. It removes the last binary digit.

Example:
5 = 101
5 >> 1 = 10 = 2

What does i & 1 mean?
Checks whether last bit is 1 or 0.
odd number → last bit is 1
even number → last bit is 0

Examples:

5 & 1 = 1
4 & 1 = 0

Full Algorithm
1. Create array ans of size n + 1
2. ans[0] = 0
3. For every number from 1 to n
    a. Remove last bit using i >> 1
    b. Add previous answer
    c. Add 1 if current number is odd or 0 if number is even

     */

    public static int[] countBits(int n) {
        int[] ans = new int[n + 1];

        for (int i = 1; i <= n; i++) {
            //i >> 1=> Remove last bit using i >> 1
            //(i & 1); => Add 1 if current number is odd or 0 if number is even
            ans[i] = ans[i >> 1] + (i & 1);
        }

        return ans;
    }

    public static void main(String[] args) {

        int n1 = 2;
        System.out.println("Input: n = " + n1);
        System.out.println("Output: " + Arrays.toString(countBits(n1)));
        System.out.println();

        int n2 = 5;
        System.out.println("Input: n = " + n2);
        System.out.println("Output: " + Arrays.toString(countBits(n2)));
        System.out.println();

        int n3 = 10;
        System.out.println("Input: n = " + n3);
        System.out.println("Output: " + Arrays.toString(countBits(n3)));
    }
}

