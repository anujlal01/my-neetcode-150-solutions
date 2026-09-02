package org.example.BitManipulation;

/*
Write a function that takes an unsigned integer and returns the number of '1' bits it has
(also known as the Hamming weight).

Note:

Note that in some languages, such as Java, there is no unsigned integer type.
In this case, the input will be given as a signed integer type.
It should not affect your implementation, as the integer's internal binary representation is the same,
 whether it is signed or unsigned. In Java, the compiler represents the signed integers
 using 2's complement notation. Therefore, in Example 3, the input represents the signed integer. -3.

Example 1:

Input: n = 00000000000000000000000000001011
Output: 3
Explanation: The input binary string 00000000000000000000000000001011 has a total of three '1' bits.
Example 2:

Input: n = 00000000000000000000000010000000
Output: 1
Explanation: The input binary string 00000000000000000000000010000000 has a total of one '1' bit.
Example 3:

Input: n = 11111111111111111111111111111101
Output: 31
Explanation: The input binary string 11111111111111111111111111111101 has a total of thirty one '1' bits.
 */
public class CountNumberOfSetBits {

    /*
    n & (n - 1)  →  clears the lowest set bit of n
    ex n= 5 = 101
       n-1 =4 = 100
      n& n-1 =  101 & 100 = 100

    ex n =4 = 100
    n-1 = 3 = 011
    n & (n-1) = 100 & 011 = 0

    n=111 = 7
    n-1= 6 = 110
    n &n-1 = 110

     */


    public static int hammingWeight(int n) {
        int count = 0;

        while (n != 0) {
            n = n & (n - 1); // clears the lowest set bit
            count++;
        }

        return count;
    }

    public static void main(String[] args) {
        // Example 1: 00000000000000000000000000001011 → Output: 3
        int n1 = 0b00000000000000000000000000001011;
        System.out.println("Example 1:");
        System.out.println("Input  : " + Integer.toBinaryString(n1));
        System.out.println("Output : " + hammingWeight(n1));

        System.out.println();

        // Example 2: 00000000000000000000000010000000 → Output: 1
        int n2 = 0b00000000000000000000000010000000;
        System.out.println("Example 2:");
        System.out.println("Input  : " + Integer.toBinaryString(n2));
        System.out.println("Output : " + hammingWeight(n2));

        System.out.println();

        // Example 3: 11111111111111111111111111111101 → Output: 31
        int n3 = 0b11111111111111111111111111111101;
        System.out.println("Example 3:");
        System.out.println("Input  : " + Integer.toUnsignedString(n3, 2));
        System.out.println("Output : " + hammingWeight(n3));
    }
}

