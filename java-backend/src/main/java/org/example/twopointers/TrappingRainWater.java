package org.example.twopointers;
/*
LeetCode 42: Trapping Rain Water

Given an array height, where each element represents the height of a vertical bar of width 1,
calculate how much water can be trapped after raining.

Total water summed across every index, using all bars

Example:

height = [0,1,0,2,1,0,1,3,2,1,2,1]

The answer is:6


Use two pointers:
left  = 0
right = n - 1
And maintain:

leftMax  = tallest bar seen from the left
rightMax = tallest bar seen from the right

water  at i = water + min(leftMax, rightMax) - height(i)

The important thing to remember is:
We compare height[left] and height[right], not leftMax and rightMax, to decide which pointer moves.

1. left[0]=0, right[11]=1  left=0<=right=1, leftmax=0,rightmax=1, min(leftmax=0,rightmax=1)= leftmax=0, water =water+ leftmax -left[0]=0+0-0=0  left++
2  left[1]=1 right[11]=1  left=1<=right=1, leftmax=1,rightmax=1,  water=wate +leftmax -left[1]=0+1-1=0  left++
3  left[2]=0 right[11]=1  left=0<=right=1, leftmax=1,rightmax=1, water=water + leftmax -left[2]=0+ 1-0=1  left++
4  left[3]=2 right[11]=1  left=2>right=1, leftmax=2,rightmax=1, water=water+rightmax -right[11]=1  + 1-1=1  right--
5  left[3]=2 right[10]=2  left=2<=right=2, leftmax=2,rightmax=2, water=leftmax -left[3]=1 + 2-2=1 left++
6 left[4]=1 right[10]=2  left=1<=right=2, leftmax=2,rightmax=2,  water=water+leftmax -left[4]=1 + 2-1=2 left++
7 left[5]=0 right[10]=2  left=0<=right=2, leftmax=2,rightmax=2,  water=water+leftmax -left[5]=2 + 2-0=4 left++
8 left[6]=1 right[10]=2  left=1<=right=2, leftmax=2,rightmax=2,  water=water+leftmax -left[6]=4 + 2-1=5 left++
9 left[7]=3 right[10]=2  left=7>right=2, leftmax=3,rightmax=2,  water=water+righttmax -right[10]=5 + 2-2=5 right--
10 left[7]=3 right[9]=1  left[7]=3>right[9]=1, leftmax=3,rightmax=2,  water=water+righttmax -right[9]=5 + 2-1=6 right--
11 left[7]=3 right[8]=2  left[7]=3>right[8]=1, leftmax=3,rightmax=2,  water=water+righttmax -right[9]=6 + 2-2=6 right--
 at thsi stage left=7 and right= 7 are equal so terminate
 water = 6
 */

public class TrappingRainWater {

    public static int trap(int[] height) {

        // If there are fewer than 3 bars, there cannot be
        // any trapped water because we need a left wall,
        // a middle position, and a right wall.
        if (height == null || height.length < 3) {
            return 0;
        }

        // Two pointers start at the two ends of the array.
        int left = 0;
        int right = height.length - 1;

        // leftMax = tallest bar we have seen so far
        // while moving from the left.
        int leftMax = 0;

        // rightMax = tallest bar we have seen so far
        // while moving from the right.
        int rightMax = 0;

        // Total amount of trapped water.
        int water = 0;

        // Continue until the two pointers meet.
        while (left <= right) {

            /*
             * If the left boundary is shorter than or equal
             * to the right boundary, we can safely process
             * the left position.
             *
             * Why?
             *
             * The amount of water at the left position is
             *
             * min(leftMax, rightMax) - height[left]
             *
             * Since leftMax <= rightMax, the limiting wall
             * is leftMax.
             */
            if (height[left] <= height[right]) {

                // Update the tallest wall seen from the left.
                if (height[left] >= leftMax) {
                    leftMax = height[left];
                } else {
                    /*
                     * The current bar is shorter than leftMax,
                     * so the difference is trapped water.
                     */
                    water += leftMax - height[left];
                }

                // Move the left pointer toward the center.
                left++;

            } else {

                /*
                 * The right boundary is shorter.
                 *
                 * Therefore rightMax is the limiting boundary
                 * for the current right position.
                 */
                if (height[right] >= rightMax) {
                    rightMax = height[right];
                } else {
                    /*
                     * Current bar is shorter than rightMax,
                     * so the difference is trapped water.
                     */
                    water += rightMax - height[right];
                }

                // Move the right pointer toward the center.
                right--;
            }
        }

        return water;
    }

    public static void main(String[] args) {

        int[] height = {
                0, 1, 0, 2, 1, 0,
                1, 3, 2, 1, 2, 1
        };

        System.out.println("Trapped Water = " + trap(height));
    }
}

