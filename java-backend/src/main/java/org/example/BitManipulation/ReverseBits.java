package org.example.BitManipulation;

/*
Reverse bits of a given 32 bits unsigned integer.

Note:


Example 1:

Input: n = 00000010100101000001111010011100
Output:    964176192 (00111001011110000010100101000000)
Explanation: The input binary string 00000010100101000001111010011100 represents the unsigned integer 43261596,
so return 964176192 which its binary representation is 00111001011110000010100101000000.
Example 2:

Input: n = 11111111111111111111111111111101
Output:   3221225471 (10111111111111111111111111111111)
Explanation: The input binary string 11111111111111111111111111111101 represents the
unsigned integer 4294967293, so return 3221225471 which its binary representation is
 10111111111111111111111111111111.
 */
public class ReverseBits {

/*
algo
Step-by-Step Algorithm

Initialize:
result = 0
Repeat 32 times:

Step 1
Extract last bit:
bit = n & 1

Step 2
Make room in result:
result = result << 1

Step 3
Add extracted bit:
result = result | bit

Step 4
Move to next bit in n:
n = n >>> 1
 */

    /*
    step through one example
    Walk Through Example

Let's use a small 8-bit example first for clarity.
Input:  00000101    which is decimal 5.

Reversed should become:  10100000

Initial State
n      = 00000101
result = 00000000

Iteration 1
Extract last bit:
n & 1 = 1
Shift result left:
00000000 -> 00000000
Add bit:
result = 00000001

Shift n right:
00000101 -> 00000010

Iteration 2
Extract last bit:
0
Shift result left:
00000001 -> 00000010
Add bit:
00000010
Shift n:
00000010 -> 00000001

Iteration 3
Extract last bit:
1
Shift result:
00000010 -> 00000100
Add bit:
00000101
Shift n:
00000001 -> 00000000

Remaining iterations just keep shifting zeros into result:
Eventually:
10100000
Correct reversed bits.

     */
    /*
     * Function to reverse bits of a 32-bit integer.
     */
    public static int reverseBits(int n) {

        // This will store the reversed result
        int result = 0;

        /*
         * We must process all 32 bits.
         *
         * Even if the number becomes 0 early,
         * we still continue because leading zeros
         * also need to be reversed.
         */
        for (int i = 0; i < 32; i++) {

            /*
             * Extract the rightmost bit from n.
             *
             * Example:
             * n = 1011
             * n & 1 = 1
             *
             * Example:
             * n = 1010
             * n & 1 = 0
             */
            int lastBit = n & 1;

            /*
             * Shift result left by 1 position
             * to make room for the next bit.
             *
             * Example:
             * 0011 -> 0110
             */
            result = result << 1;

            /*
             * Add the extracted bit into result.
             *
             * OR operation inserts the bit.
             */
            result = result | lastBit;

            /*
             * Unsigned right shift n by 1.
             *
             * This moves to the next bit.
             *
             * IMPORTANT:
             * We use >>> instead of >>
             * so that Java fills left side with 0.
             */
            n = n >>> 1;
        }

        return result;
    }

    /*
     * Helper function to print a 32-bit binary string.
     */
    public static String toBinary(int n) {

        // Convert integer to binary string
        String binary = Integer.toBinaryString(n);

        /*
         * Integer.toBinaryString() may not include leading zeros.
         *
         * We pad with zeros to always show 32 bits.
         */
        while (binary.length() < 32) {
            binary = "0" + binary;
        }

        return binary;
    }

    public static void main(String[] args) {

        /*
         * Example 1
         */
        int n1 = 43261596;

        System.out.println("Example 1");
        System.out.println("Input Decimal : " + n1);
        System.out.println("Input Binary  : " + toBinary(n1));

        int reversed1 = reverseBits(n1);

        System.out.println("Output Decimal: " + reversed1);
        System.out.println("Output Binary : " + toBinary(reversed1));

        System.out.println();

        /*
         * Example 2
         *
         * In Java, -3 is stored internally
         * using 32-bit two's complement.
         */
        int n2 = -3;

        System.out.println("Example 2");
        System.out.println("Input Decimal : " + n2);
        System.out.println("Input Binary  : " + toBinary(n2));

        int reversed2 = reverseBits(n2);

        System.out.println("Output Decimal: " + reversed2);
        System.out.println("Output Binary : " + toBinary(reversed2));
    }
}

