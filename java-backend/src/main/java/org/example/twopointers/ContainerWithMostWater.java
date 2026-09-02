package org.example.twopointers;

/*
Problem statement: You're given an integer array height of length n, where height[i]
represents the height of a vertical line at position i.

Find two lines that, together with the x-axis, form a container that holds the most water.
Return the maximum amount of water it can store.

The container's width is the horizontal distance between the two chosen lines, and
its height is limited by the shorter of the two lines (water spills over the shorter side).
You can't tilt the container.

Formally: maximize min(height[i], height[j]) * (j - i) over all pairs i < j.

Max area from exactly two chosen lines


1. Set up two pointers — one at the very left of the array (left = 0), one at the very right (right = n - 1).
2. Also keep a maxArea variable starting at 0.
3. Repeat while left is still before right:
    a. Compute the current container's area. The width is the distance between the two pointers (right - left).
        The height is limited by whichever of the two lines is shorter (min(height[left], height[right])) — water spills over the shorter side, so it doesn't matter how tall the other one is. b. Update maxArea if this container's area is bigger than what you've seen so far. c. Decide which pointer to move. Compare height[left] and height[right]:
4.  If the left line is shorter, move left one step inward (left++).
5.  If the right line is shorter (or they're equal), move right one step inward (right--).
The reasoning: the shorter line is the one capping your current area. Keeping it in place and moving the other pointer can only shrink your width without any chance of raising the cap — so it's guaranteed not to help. Moving the shorter one is the only move that has a chance of finding a taller line and improving the result.
6. Stop when the pointers meet (left == right) — at that point there's no width left, so you're done.
Return maxArea.

Trace on height = [2,3,18,5,7,17,6]
index:   0 1 2  3 4 5  6
height:  2 3 18 5 7 17 6

left=0, right=6, maxArea=0

step	left	right	height[left]	height[right]	width	area	        maxArea	move
1	    0	    6	    2	            6	            6	    min(2,6)×6 = 12	12	left shorter → left++
2	    1	    6	    3	            6	            5	    min(3,6)×5 = 15	15	left shorter → left++
3	    2	    6	    18	            6	            4	    min(18,6)×4 = 24	24	right shorter → right--
4	    2	    5	    18	            17	            3	    min(18,17)×3 = 51	51	right shorter → right--
5	    2	    4	    18	            7	            2	    min(18,7)×2 = 14	51	right shorter → right--
6	    2	    3	    18	            5	            1	    min(18,5)×1 = 5	51	right shorter → right--
—	    2	    2	—	—	—	—	—	left == right → stop

Answer: 51, at i=2, j=5 (heights 18 and 17). Brute force over all 21
pairs confirms 51 is indeed the global max — matches.

 */
public class ContainerWithMostWater {
    public static int maxArea(int[] height) {
        // Two pointers starting at the two ends of the array.
        // We start with the widest possible container and shrink inward,
        // because width can only decrease as the pointers move toward
        // each other — so we want to explore the widest options first
        // and only give up width when we have a reason to.
        int left = 0;
        int right = height.length - 1;

        // Tracks the best (largest) area we've found so far across all
        // the containers we check. Starts at 0 since we haven't checked
        // anything yet.
        int maxArea = 0;

        // Keep going until the two pointers meet in the middle.
        // Once left == right, there's no width left between them, so
        // there's nothing more to check.
        while (left < right) {

            // The width of the current container is just the distance
            // between the two pointers.
            int width = right - left;

            // The height of the container is capped by the SHORTER of
            // the two lines — water poured in would spill out over the
            // shorter wall, so the taller wall's extra height is wasted.
            int currentHeight = Math.min(height[left], height[right]);

            // Area = width * height, the amount of water this specific
            // pair of lines could hold.
            int currentArea = width * currentHeight;

            // If this container holds more water than anything we've
            // seen so far, update our running best.
            maxArea = Math.max(maxArea, currentArea);

            // Now decide which pointer to move inward.
            //
            // Key insight: whichever line is SHORTER is the one limiting
            // our current area. If we move the TALLER line inward instead,
            // the width only shrinks and the height is still capped by the
            // same short line (or possibly an even shorter one) — so that
            // move can never produce a better result than what we already
            // have. It's provably useless.
            //
            // Moving the SHORTER line, on the other hand, is the only move
            // that has any chance of finding a taller line further in,
            // which could raise the height cap and produce a bigger area
            // even though the width shrank.
            //
            // So: always advance the pointer at the shorter line.
            if (height[left] < height[right]) {
                // Left line is the bottleneck — move it inward, hoping
                // to find something taller.
                left++;
            } else {
                // Right line is the bottleneck (or the two are equal,
                // in which case it doesn't matter which we move) —
                // move it inward instead.
                right--;
            }
        }

        // At this point left and right have met, meaning we've checked
        // every "useful" pair of lines without ever having to check all
        // O(n^2) pairs explicitly. Return the best area we found.
        return maxArea;
    }
}