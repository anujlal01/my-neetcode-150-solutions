package org.example.stack;

import java.util.Stack;

public class NextHotTemp {

    /**
     * For each day:
     *
     * 1. While the current temperature is warmer than the temperature at the top index in the stack, it means we found the next warmer day for that previous index.
     * 2. Pop that index and set its answer as the difference in days.
     * 3. Push the current day index onto the stack.
     * 4. At the end, any indices left in the stack have no warmer future day → answer is 0.
     *
     *
     * What stack stores
     *
     * Stack stores:
     *
     * indices of days with decreasing temperatures
     * (top = most recent colder day)
     * 🔥 Example with FULL stack states
     * temperatures = [73,74,75,71,69,72,76,73]
     *
     * We show:
     *
     * stack = indices (with values)
     * what gets removed
     * result updates
     * Day 0 → 73
     * stack = [0(73)]
     * Day 1 → 74
     * Compare with stack top:
     * 74 > 73 → pop 0
     * remove 0(73) → result[0]=1
     * stack = []
     *
     * Push 1:
     *
     * stack = [1(74)]
     * Day 2 → 75
     * 75 > 74 → pop 1
     * remove 1(74) → result[1]=1
     * stack = []
     *
     * Push 2:
     *
     * stack = [2(75)]
     * Day 3 → 71
     * stack = [2(75), 3(71)]
     *
     * (no removal, 71 < 75)
     *
     * Day 4 → 69
     * stack = [2(75), 3(71), 4(69)]
     * Day 5 → 72
     *
     * Now we compare from top:
     *
     * Step 1:
     *
     * 72 > 69 → pop 4
     *
     * remove 4(69) → result[4]=1
     * Step 2:
     *
     * 72 > 71 → pop 3
     *
     * remove 3(71) → result[3]=2
     * Stop:
     *
     * 72 < 75 → cannot pop 2
     *
     * Now push 5:
     *
     * stack = [2(75), 5(72)]
     * Day 6 → 76
     *
     * Now multiple removals:
     *
     * Step 1:
     *
     * 76 > 72 → pop 5
     *
     * result[5]=1
     * Step 2:
     *
     * 76 > 75 → pop 2
     *
     * result[2]=4
     *
     * Push 6:
     *
     * stack = [6(76)]
     * Day 7 → 73
     * stack = [6(76), 7(73)]
     *
     * (no removals since 73 < 76)
     *
     * ✅ Final result
     * [1,1,4,2,1,1,0,0]
     */

    public int[] dailyTemperatures(int[] temperatures) {
        int n = temperatures.length;
        int[] result = new int[n];

        Stack<Integer> stack = new Stack<>(); // stores indices

        for (int i = 0; i < n; i++) {

            // resolve all colder previous days
            while (!stack.isEmpty() &&
                    temperatures[i] > temperatures[stack.peek()]) {

                int prev = stack.pop();
                result[prev] = i - prev;
            }

            stack.push(i);
        }

        return result;
    }
}
