package org.example.advancegraph;
/*
There are n cities connected by some number of flights. You are given an array flights
where flights[i] = [fromi, toi, pricei] indicates that there is a flight from city
fromi to city toi with cost pricei.

You are also given three integers src, dst, and k, return the cheapest price from src to dst with
at most k stops. If there is no such route, return -1.

Example 1:

Input: n = 4, flights = [[0,1,100],[1,2,100],[2,0,100],[1,3,600],[2,3,200]], src = 0, dst = 3, k = 1
Output: 700

n = number fo city
flights
src =from city
dst = to city
k = max number of stops

 */

import java.util.Arrays;

public class ChepaestFlightwithKStops {

    /*
    This is different from the previous problem of shortestDIstance in one critical way:
Previous problem: shortest path, no restriction on how many stops
This problem: cheapest path, but at most k stops (meaning at most k+1 edges)
What does "k stops" mean?

0 stops = direct flight only (1 edge: src → dst)
1 stop = one city in between (2 edges: src → mid → dst)
k stops = k cities in between (k+1 edges)

    n = 4
flights = [[0,1,100],[1,2,100],[2,0,100],[1,3,600],[2,3,200]]
src = 0, dst = 3, k = 1
Building the graph:
0 → 1 (cost 100)
1 → 2 (cost 100)
2 → 0 (cost 100)
1 → 3 (cost 600)
2 → 3 (cost 200)
Visually:
              100               600
        0 ─────────────► 1 ─────────────► 3
        ▲                │                ▲
        │            100 │                │ 200
        │                ▼                │
        └────────────── 2 ────────────────┘
              100
        (2→0 also exists, cost 100, but leads away from dst)


        We need cheapest path from 0 → 3 with at most 1 stop.
All possible paths and their stop counts:
PathStopsCost0 → 1 → 31 stop (node 1)100 + 600 = 7000 → 1 → 2 → 32 stops100 + 100 + 200 = 400 ❌ (exceeds k=1)
Only 0 → 1 → 3 is valid with k=1. Answer = 700 ✅


Instead of processing node by node (like Dijkstra), Bellman-Ford processes all edges,
round by round. Each round = allowing one more flight/hop. After round 1,
you know the cheapest cost using at most 1 flight. After round 2, at most 2 flights. After k+1 rounds,
at most k+1 flights (= k stops).


Step-by-Step Logic:
1. Initialize costs array
Set cost of reaching src = 0. Set cost of reaching every other city = infinity. This array means "cheapest price to reach this city so far."
2. Repeat exactly k+1 times (one per allowed flight)
Each iteration represents allowing one additional flight in your journey.
3. In each iteration — snapshot first, then relax ALL edges
This is crucial: take a copy of the current costs array before the round begins. Then for every flight [from, to, price], check: "If I already know how to reach from cheaply, can I reach to cheaper by taking this flight?" Use the snapshot (not the live array) to look up the cost of from. This prevents using multiple new edges in the same round, which would violate the stop count.
4. Update if cheaper
If snapshot[from] + price < cost[to], update cost[to].
5. After k+1 rounds, check the destination
If cost[dst] is still infinity → no valid route exists → return -1. Otherwise return cost[dst].

Why the Snapshot (Temp Copy) Matters So Much
Without the snapshot, in a single round you might chain:

Update cost[1] using edge 0→1
Then immediately update cost[2] using edge 1→2 (using the freshly updated cost[1])
That means you used 2 edges in 1 round — breaking the stop constraint!

The snapshot freezes costs at the start of each round, so each round can only add exactly one more hop.

Full Dry Run — Example 1
k = 1, so we run 2 rounds (k+1 = 2 flights allowed)
src = 0, dst = 3
Initial costs:
Node    0   1   2   3
cost    0   ∞   ∞   ∞

           100               600
        0 ─────────────► 1 ─────────────► 3
        ▲                │                ▲
        │            100 │                │ 200
        │                ▼                │
        └────────────── 2 ────────────────┘
              100

Round 1 (snapshot = [0, ∞, ∞, ∞]) — at most 1 flight:
Edge            Calculation             Update?
0→1 (100)       snap[0]+100 = 100 < ∞   cost[1] = 100
1→2 (100)       snap[1]+100 = ∞         No
2→0 (100)       snap[2]+100 = ∞         No
1→3 (600)       snap[1]+600 = ∞         No
2→3 (200)       snap[2]+200 = ∞         No

After Round 1:
Node            0       1       2       3
cost            0       100     ∞       ∞

Round 2 (snapshot = [0, 100, ∞, ∞]) — at most 2 flights:
Edge                Calculation                         Update?
0→1 (100)           snap[0]+100 = 100, not < 100        No
1→2 (100)           snap[1]+100 = 200 < ∞               cost[2] = 200
2→0 (100)           snap[2]+100 = ∞                     No
1→3 (600)           snap[1]+600 = 700 < ∞               cost[3] = 700
2→3 (200)           snap[2]+200 = ∞                     No

After Round 2:
Node            0       1       2       3
cost            0       100     200     700

cost[3] = 700 → Answer = 700 ✅
Note: The path 0→1→2→3 (cost 400) was never reachable within k=1 stop, so it correctly wasn't considered.
     */


    public static int findCheapestPrice(int n, int[][] flights, int src, int dst, int k) {
        /*
        n = number of cities

        src =from city
        dst = to city
        k = max number of stops
         */

        //main logic
       // "If I already know a way to reach from, does flying from from to to beat what I
        // currently know about reaching to?"
        //if cost[from] + price < cost[to]:
        //    cost[to] = cost[from] + price
        /*
        Notice: even though cost[1] just became 100 (via the very first flight in this round1123Welcome
        ), t
        he edge 1→2 still sees ∞, because it reads snapshot, not cost.
        This is the snapshot doing its job — it prevents 0→1→2 from being counted as happening in round 1.
         */




        // ─────────────────────────────────────────────────────────────
        // STEP 1: INITIALIZE THE COST ARRAY
        // ─────────────────────────────────────────────────────────────
        // cost[i] = cheapest price found so far to reach city i from src
        //
        // Initially:
        //   cost[src] = 0       → we are already at the source, zero cost
        //   cost[i]   = ∞       → all other cities are unreachable until proven otherwise
        //
        // We use Integer.MAX_VALUE / 2 instead of Integer.MAX_VALUE
        // to avoid integer overflow when we do:  cost[from] + price
        // (MAX_VALUE + any positive number would overflow to negative)

        int[] cost = new int[n];
        Arrays.fill(cost, Integer.MAX_VALUE / 2); // fill all with "infinity"
        cost[src] = 0;                            // source costs 0 to reach itself

        // ─────────────────────────────────────────────────────────────
        // STEP 2: RUN BELLMAN-FORD FOR EXACTLY k+1 ITERATIONS
        // ─────────────────────────────────────────────────────────────
        // WHY k+1 iterations?
        //   k stops means k intermediate cities → k+1 flights/edges used
        //   Each iteration of this loop allows ONE more flight
        //   So after k+1 iterations, we've allowed at most k+1 flights = k stops
        //
        // Example: k=1 → 2 iterations → at most 2 flights → at most 1 stop

        for (int i = 0; i <= k; i++) {

            // ── CRITICAL: TAKE A SNAPSHOT BEFORE THIS ROUND ───────────
            // We MUST work from a copy of cost[] taken at the START of this round
            // NOT the live cost[] array that gets updated during this round
            //
            // WHY? Without snapshot, within a single round we might:
            //   Round 1, edge 0→1: update cost[1] = 100  (using cost[0]=0)
            //   Round 1, edge 1→3: update cost[3] = 700  (using the JUST-updated cost[1])
            //   → This chains 2 edges in 1 round = 2 flights counted as 1 = WRONG!
            //
            // With snapshot, edge 1→3 uses snapshot[1] which was ∞ at round start
            // → cost[3] stays ∞ in round 1, and correctly gets updated in round 2
            //
            // The snapshot ENFORCES that each round adds exactly ONE flight

            int[] snapshot = Arrays.copyOf(cost, n); // freeze current state

            // ── RELAX ALL EDGES USING THE SNAPSHOT ────────────────────
            // For every flight [from, to, price]:
            //   Check if we can reach 'to' more cheaply by flying from 'from'
            //   Use snapshot[from] — the cost to reach 'from' BEFORE this round

            for (int[] flight : flights) {
                int from = flight[0]; // departure city
                int to = flight[1]; // arrival city
                int price = flight[2]; // flight cost

                // snapshot[from] = cheapest way to reach 'from' using flights so far
                // snapshot[from] + price = cost to reach 'to' via 'from'
                //
                // If snapshot[from] is still ∞, city 'from' was unreachable
                // before this round — no point trying to fly from there
                //
                // If the new total cost is cheaper than what we currently
                // know for 'to', update cost[to]

                if (snapshot[from] != Integer.MAX_VALUE / 2) {        // 'from' is reachable
                    int newCost = snapshot[from] + price;              // cost via this flight
                    if (newCost < cost[to]) {                          // is it cheaper?
                        cost[to] = newCost;                            // update live cost array
                    }
                }
            }

            // After this iteration:
            //   cost[i] now reflects the cheapest way to reach city i
            //   using at most (i+1) flights from the very first iteration
        }

        // ─────────────────────────────────────────────────────────────
        // STEP 3: RETURN THE RESULT
        // ─────────────────────────────────────────────────────────────
        // After k+1 iterations, cost[dst] holds the cheapest price to
        // reach the destination using at most k+1 flights (k stops)
        //
        // If cost[dst] is still "infinity" → destination is unreachable
        // within k stops → return -1 as required by the problem

        return cost[dst] == Integer.MAX_VALUE / 2 ? -1 : cost[dst];
    }

    // ─────────────────────────────────────────────────────────────────
    // MAIN METHOD — Tests Example 1 and additional edge cases
    // ─────────────────────────────────────────────────────────────────
    public static void main(String[] args) {

        // ── Example 1 ──────────────────────────────────────────────
        // Flights: 0→1(100), 1→2(100), 2→0(100), 1→3(600), 2→3(200)
        // src=0, dst=3, k=1 (at most 1 stop)
        //
        // Valid paths within k=1:
        //   0→1→3 = 100+600 = 700  ✅ (1 stop: city 1)
        //   0→1→2→3 = 400          ❌ (2 stops: cities 1 and 2, exceeds k=1)
        //
        // Expected output: 700
        int n1 = 4;
        int[][] flights1 = {{0, 1, 100}, {1, 2, 100}, {2, 0, 100}, {1, 3, 600}, {2, 3, 200}};
        System.out.println("Example 1: " + findCheapestPrice(n1, flights1, 0, 3, 1));
        // → 700

        // ── Example 2 ──────────────────────────────────────────────
        // Flights: 0→1(100), 1→2(100), 0→2(500)
        // src=0, dst=2, k=1 (at most 1 stop)
        //
        // Valid paths within k=1:
        //   0→2     = 500  ✅ (0 stops, direct)
        //   0→1→2   = 200  ✅ (1 stop: city 1)
        //
        // Expected output: 200
        int n2 = 3;
        int[][] flights2 = {{0, 1, 100}, {1, 2, 100}, {0, 2, 500}};
        System.out.println("Example 2: " + findCheapestPrice(n2, flights2, 0, 2, 1));
        // → 200

        // ── Example 3 ──────────────────────────────────────────────
        // Flights: 0→1(100), 1→2(100), 0→2(500)
        // src=0, dst=2, k=0 (NO stops allowed — direct flight only)
        //
        // Valid paths within k=0:
        //   0→2 = 500  ✅ (0 stops, direct)
        //   0→1→2      ❌ (1 stop, exceeds k=0)
        //
        // Expected output: 500
        int n3 = 3;
        int[][] flights3 = {{0, 1, 100}, {1, 2, 100}, {0, 2, 500}};
        System.out.println("Example 3: " + findCheapestPrice(n3, flights3, 0, 2, 0));
        // → 500

        // ── Example 4 (Impossible) ──────────────────────────────────
        // Flights: 0→1(100)
        // src=0, dst=2, k=1
        //
        // City 2 has no incoming flights at all → completely unreachable
        //
        // Expected output: -1
        int n4 = 3;
        int[][] flights4 = {{0, 1, 100}};
        System.out.println("Example 4: " + findCheapestPrice(n4, flights4, 0, 2, 1));
        // → -1
    }
}
