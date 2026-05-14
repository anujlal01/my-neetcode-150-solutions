package org.example.twopointers;


/*
    Think of the array:

    height = [1,8,6,2,5,4,8,3,7]

    Each number is a vertical line:

    index:   0 1 2 3 4 5 6 7 8
    height:  1 8 6 2 5 4 8 3 7

    So visually, you have bars like:

            |
            |       |
            |   |   |       |
            |   |   |   |   |
            |   |   |   |   |   |
            -------------------------------- (x-axis)

 The width = distance between them = (j - i)
The height = smaller of the two lines

Area = min(height[i], height[j]) * (j - i)
Width → (right - left) (decreases as pointers move inward)
Height → limited by the shorter line

Start with the widest container possible:

left = 0
right = n - 1
Step 2:

At each step:

Compute area
Update max
Move one pointer
❗ Critical Insight (this is the whole problem)

👉 Always move the pointer pointing to the shorter line

 */

public class containeWithMostWater {

    public static int maxArea(int[] height) {
        int left = 0, right = height.length - 1;
        int maxArea = 0;

        while (left < right) {
            int h = Math.min(height[left], height[right]);
            int w = right - left;
            int area = h * w;

            maxArea = Math.max(maxArea, area);

            if (height[left] < height[right]) {
                left++;
            } else {
                right--;
            }
        }

        return maxArea;
    }

    public static void main(String[] args) {
        int[] height = {1, 8, 6, 2, 5, 4, 8, 3, 7};
        System.out.println("Max Area = " + maxArea(height));
    }
}

