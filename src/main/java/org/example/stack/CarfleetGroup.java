package org.example.stack;

import java.util.Arrays;

/**
 * There are n cars going to the same destination along a one-lane road. The destination is target miles away.
 * <p>
 * You are given two integer array position and speed, both of length n, where position[i] is the position of the ith car and speed[i] is the speed of the ith car (in miles per hour).
 * <p>
 * A car can never pass another car ahead of it, but it can catch up to it and drive bumper to bumper at the same speed. The faster car will slow down to match the slower car's speed. The distance between these two cars is ignored (i.e., they are assumed to have the same position).
 * <p>
 * A car fleet is some non-empty set of cars driving at the same position and same speed. Note that a single car is also a car fleet.
 * <p>
 * If a car catches up to a car fleet right at the destination point, it will still be considered as one car fleet.
 * <p>
 * Return the number of car fleets that will arrive at the destination.
 * <p>
 * Example 1:
 * <p>
 * Input: target = 12, position = [10,8,0,5,3], speed = [2,4,1,1,3]
 * Output: 3
 * Explanation:
 * The cars starting at 10 (speed 2) and 8 (speed 4) become a fleet, meeting each other at 12.
 * The car starting at 0 does not catch up to any other car, so it is a fleet by itself.
 * The cars starting at 5 (speed 1) and 3 (speed 3) become a fleet, meeting each other at 6. The fleet moves at speed 1 until it reaches target.
 * Note that no other cars meet these fleets before the destination, so the answer is 3.
 */
public class CarfleetGroup {

    /*
    position[i] → index in array
Refers to the i-th car
Just an identifier
2. position[i] = value → actual location on road
Distance from start (in miles)
position[i] = 0

👉 This means:
That car is at the starting point (0 miles)
The car with larger position value
10 > 8 > 5 > 3 > 0
So ordering on road is:
target ← 10 ← 8 ← 5 ← 3 ← 0


Compute how long each car takes to reach the target.
Process cars from closest to target → farthest, and merge fleets based on time.

🧠 Key Insight
A car behind can only join a fleet if it reaches at or before the fleet ahead.
So we compare times, not speeds.
⚙️ Algorithm (step-by-step in English)

Pair each car: (position, time to reach target)

time = (target - position) / speed
Sort cars by position descending (closest to target first)
Traverse:
Keep track of the current slowest time (fleet time)
For each car:
If its time > current fleet time → new fleet
Else → it joins the existing fleet

example
arget = 12
position = [10,8,0,5,3]
speed    = [ 2,4,1,1,3]

Compute time
pos=10 → time = (12-10)/2 = 1
pos=8  → time = (12-8)/4 = 1
pos=0  → time = 12/1 = 12
pos=5  → time = 7/1 = 7
pos=3  → time = 9/3 = 3
Step 2: Sort by position (descending)
[(10,1), (8,1), (5,7), (3,3), (0,12)]



     */
    public int carFleet(int target, int[] position, int[] speed) {
        int n = position.length;

        // pair position + time
        double[][] cars = new double[n][2];

        for (int i = 0; i < n; i++) {
            cars[i][0] = position[i];
            cars[i][1] = (double) (target - position[i]) / speed[i];
        }

        // sort by position descending
        Arrays.sort(cars, (a, b) -> Double.compare(b[0], a[0]));

        int fleets = 0;
        double fleetTime = 0;

        for (int i = 0; i < n; i++) {
            double time = cars[i][1];

            if (time > fleetTime) {
                fleets++;
                fleetTime = time;
            }
        }

        return fleets;
    }
}
