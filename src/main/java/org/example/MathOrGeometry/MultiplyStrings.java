package org.example.MathOrGeometry;

/*
Given two non-negative integers num1 and num2 represented as strings, return the product of num1 and num2, also represented as a string.

Note: You must not use any built-in BigInteger library or convert the inputs to integer directly.

Example 1:

Input: num1 = "2", num2 = "3"
Output: "6"
Example 2:

Input: num1 = "123", num2 = "456"
Output: "56088"

 */
public class MultiplyStrings {

    /*
      num1 = "123"
      num2 = "456"

       4 5 6   => num2
     x 1 2 3   => num1   =

     first didgit of multiplication goes at index : p2 = i + j + 1
     second digit of ,ultiplication goes ast index p1 = i + j

     size of the result array = m + n
     Full Position Table
    Multiplication	i	j	p1	p2
        3 × 6	    2	2	4	5
        3 × 5	    2	1	3	4
        3 × 4	    2	0	2	3
        2 × 6	    1	2	3	4
        2 × 5	    1	1	2	3
        2 × 4	    1	0	1	2
        1 × 6	    0	2	2	3
        1 × 5	    0	1	1	2
        1 × 4	    0	0	0	1
     */


    public String multiply(String num1, String num2) {

        // Edge case
        if (num1.equals("0") || num2.equals("0")) {
            return "0";
        }

        int m = num1.length();
        int n = num2.length();

        int[] result = new int[m + n];

        // Multiply from right to left
        for (int i = m - 1; i >= 0; i--) {

            int digit1 = num1.charAt(i) - '0';

            for (int j = n - 1; j >= 0; j--) {

                int digit2 = num2.charAt(j) - '0';

                int product = digit1 * digit2;

                // Positions in result array
                int p1 = i + j;   //second didgit
                int p2 = i + j + 1;  //first digit

                // Add existing value
                int sum = product + result[p2];

                result[p2] = sum % 10;
                result[p1] += sum / 10;
            }
        }

        // Build final string
        StringBuilder sb = new StringBuilder();

        for (int num : result) {
            // Skip leading zeros
            if (!(sb.length() == 0 && num == 0)) {
                sb.append(num);
            }
        }

        return sb.toString();
    }
}

