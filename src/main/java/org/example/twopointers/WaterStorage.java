package org.example.twopointers;

public class WaterStorage {
    /*

    Water at index i depends on the minimum of the tallest bar on the
    left and right, minus the current height.

🔑 Core Formula
For each index i:
water[i] = min(maxLeft[i], maxRight[i]) - height[i]


reason we increment shorter max side
Tiny concrete trace
height = [0, 1, 0, 2, ... , 3]
          L                   R
leftMax=0, rightMax=3
height[L]=0 <= height[R]=3 → process left.

leftMax = max(0,0) = 0
water += 0 - 0 = 0
left++ → now L points at index 1





Given n non-negative integers representing an elevation map where the width of each bar is 1,
compute how much water it can trap after raining.

Algorithm

Initialize:

left = 0, right = n - 1
leftMax = 0, rightMax = 0
water = 0
While left < right:
    If height[left] < height[right]:
        If height[left] >= leftMax → update leftMax
        Else → water += leftMax - height[left]
        Move left++
    Else:
        If height[right] >= rightMax → update rightMax
        Else → water += rightMax - height[right]
        Move right--

Example 1:

Input: height = [0,1,0,2,1,0,1,3,2,1,2,1]
Output: 6
Explanation: The above elevation map (black section) is represented by array
[0,1,0,2,1,0,1,3,2,1,2,1].
In this case, 6 units of rain water (blue section) are being trapped.
Example 2:

Input: height = [4,2,0,3,2,5]
Output: 9

walk through of first example
Step	Left idx	Left val	Right idx	Right val	LeftMax	    RightMax	Action	Water added	Total Water
1	    0	        0	        11	        1	        max(0,0)=0	0	        LEFT	0	        0
2	    1	        1	        11	        1	        max(0,1)=1	max(0,1)=1	RIGHT	0	        0
3	    1	        1	        10	        2	        1	        max(1,2)=2	LEFT	0	        0
4	    2	        0	        10	        2	        max(1,0)=1	2	        LEFT	1	        1
5	    3	        2	        10	        2	        max(1,2)=2	2	        RIGHT	0	        1
6	    3	        2	        9	        1	        2	        max(2,1)=2	RIGHT	1	        2
7	    3	        2	        8	        2	        2	        max(2,2)=2	RIGHT	0	        2
8	    3	        2	        7	        3	        2	        3	        LEFT	0	        2
9	    4	        1	        7	        3	        max(2,1)=2	3	        LEFT	1	        3
10	    5	        0	        7	        3	        max(2,0)=2	3	        LEFT	2	        5
11	    6	        1	        7	        3	        max(2,1)=2	3	        LEFT	1	        6

     */

    public static int trap(int[] height) {
        int left = 0, right = height.length - 1;
        int leftMax = 0, rightMax = 0;
        int water = 0;

        int step = 1;

        while (left < right) {
            System.out.println("Step " + step++);
            System.out.println("left=" + left + " (" + height[left] + "), right=" + right + " (" + height[right] + ")");

            if (height[left] < height[right]) {

                // update leftMax
                int oldLeftMax = leftMax;
                leftMax = Math.max(leftMax, height[left]);

                System.out.println("leftMax = max(" + oldLeftMax + ", " + height[left] + ") = " + leftMax);

                int trapped = leftMax - height[left];
                water += trapped;

                System.out.println("water += " + leftMax + " - " + height[left] + " = " + trapped);
                System.out.println("Total water = " + water);

                left++;

            } else {

                // update rightMax
                int oldRightMax = rightMax;
                rightMax = Math.max(rightMax, height[right]);

                System.out.println("rightMax = max(" + oldRightMax + ", " + height[right] + ") = " + rightMax);

                int trapped = rightMax - height[right];
                water += trapped;

                System.out.println("water += " + rightMax + " - " + height[right] + " = " + trapped);
                System.out.println("Total water = " + water);

                right--;
            }

            System.out.println("-----------------------------------");
        }

        return water;
    }

    public static void main(String[] args) {
        int[] height = {0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1};

        int result = trap(height);

        System.out.println("FINAL TRAPPED WATER = " + result);
    }
}

