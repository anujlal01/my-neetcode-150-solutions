package org.example.greedy;

public class GasStaionRun {
    /*
    assumption based on example
    1. At your starting station you collect gas[start]
    2. You pay cost[start] to travel to the next station
    3. Upon arriving at each subsequent station you collect its gas
    4. You pay that station's cost to move forward
    5. Repeat until you get back to start

    question also mentioned that
    "If there exists a solution, it is guaranteed to be unique"
    it is not saying multiple solution exists or it is not asking for minimum cost solutio


 1.    If total gas < total consumption (ie cost)  → impossible

        sum(gas) < sum(cost) → return -1

        Because you simply don’t have enough fuel overall.

2. Greedy Reset Rule (Key Idea)

If starting from index start, your tank becomes negative at index i:

👉 Then any index between start and i cannot be a valid starting point

Why?

Because:

You already failed with the best possible accumulated gas from start
Any later index starts with less fuel advantage

So you can safely:

start = i + 1
     */

    //rember there is only one unique solution as per question

    /* steps
    initialize:

totalTank = 0   //totalTank → “Do I have enough gas overall?”


currentTank = 0  // ( thsi resets to 0 if currentTank becomes zero)
                 //Can I reach the next station from my chosen start
start = 0

Traverse all stations:

For each i:

diff = gas[i] - cost[i]
totalTank = totalTank + diff
currentTank = currentTank + diff

If:

currentTank < 0

then:

reset:

start = i + 1
currentTank = 0

After loop:
if totalTank >= 0 → return start
else → return -1


gas  = [1,2,3,4,5]
cost = [3,4,5,1,2]
diff = [-2,-2,-2,+3,+3]
Iteration
i	diff	currentTank	totalTank	action
0	-2	    -2	        -2	        ❌ reset → start = 1
1	-2	    -2	        -4	        ❌ reset → start = 2
2	-2	    -2	        -6	        ❌ reset → start = 3
3	+3	     3	        -3	        ok
4	+3	     6	         0	        ok

Walkthrough Example 2
gas  = [2,3,4]
cost = [3,4,3]
diff = [-1,-1,+1]
i	currentTank	                totalTank
0	-1 → reset start=1	        -1
1	-1 → reset start=2	        -2
2	+1	-1

Final:
totalTank = -1 < 0 → return -1

Complexity
Time: O(n)
Space: O(1)

     */


    /**
     * Returns the starting index if the circuit can be completed,
     * otherwise returns -1.
     */
    public static int canCompleteCircuit(int[] gas, int[] cost) {
        int totalTank = 0;     // Tracks total net gas across all stations
        int currentTank = 0;   // Tracks gas from current starting point
        int start = 0;         // Candidate starting index

        for (int i = 0; i < gas.length; i++) {

            // Step 1: compute net gas at this station
            int diff = gas[i] - cost[i];

            // Step 2: update both tanks
            totalTank += diff;
            currentTank += diff;

            // Step 3: if currentTank becomes negative, reset start
            if (currentTank < 0) {
                // This start cannot work, move to next index
                start = i + 1;

                // Reset current tank since we're starting fresh
                currentTank = 0;
            }
        }

        // Step 4: final decision
        return (totalTank >= 0) ? start : -1;
    }

    /**
     * Helper method to print detailed step-by-step execution
     */
    public static void debugRun(int[] gas, int[] cost) {
        int totalTank = 0;
        int currentTank = 0;
        int start = 0;

        System.out.println("Index | gas | cost | diff | totalTank | currentTank | start");
        System.out.println("-------------------------------------------------------------");

        for (int i = 0; i < gas.length; i++) {
            int diff = gas[i] - cost[i];

            int prevTotal = totalTank;
            int prevCurrent = currentTank;

            totalTank += diff;
            currentTank += diff;

            System.out.printf(
                    "%5d | %3d | %4d | %4d | %9d | %11d | %5d",
                    i, gas[i], cost[i], diff, totalTank, currentTank, start
            );

            if (currentTank < 0) {
                System.out.print("  <-- reset (currentTank < 0)");
                start = i + 1;
                currentTank = 0;
            }

            System.out.println();
        }

        System.out.println("\nFinal totalTank = " + totalTank);
        System.out.println("Result start index = " + (totalTank >= 0 ? start : -1));
    }

    public static void main(String[] args) {

        int[] gas1 = {1, 2, 3, 4, 5};
        int[] cost1 = {3, 4, 5, 1, 2};

        int[] gas2 = {2, 3, 4};
        int[] cost2 = {3, 4, 3};

        System.out.println("=== Example 1 ===");
        debugRun(gas1, cost1);
        System.out.println("Answer: " + canCompleteCircuit(gas1, cost1));

        System.out.println("\n=== Example 2 ===");
        debugRun(gas2, cost2);
        System.out.println("Answer: " + canCompleteCircuit(gas2, cost2));
    }
}
