package org.example.amazon;

/*
Allocate Instance Cost

You repeatedly perform an allocation:

Find the machine with the current maximum capacity.
Find the machine with the current minimum non-zero capacity.
The cost of this allocation = max + min.
The min-capacity machine is consumed entirely — its capacity drops to 0.
The max-capacity machine is decremented by the min's capacity (i.e., max -= min), so it may still have
leftover capacity for future allocations.
 */

/*

Sort once: Sort machine indices by their original capacity — this lets you sweep left to right to always find the next smallest non-zero one, since capacities only ever go to zero (never come back up).
Max-heap: Push all (-capacity, index) pairs into a heap so the top always gives the current largest. Since capacities change over time, some heap entries become stale — you handle this with lazy deletion: when you pop the top, check if it still matches the machine's actual current capacity. If not, discard and pop again.
Loop while more than one machine is active:
Pop the heap until you find a valid (non-stale) max entry.
Advance the min-pointer until you find a machine whose current capacity is still > 0.
If either search runs out, stop.
cost = max + min, add to total_cost.
Zero out the min machine, decrement the max machine by min.
If the max machine still has capacity left, push it back onto the heap; otherwise it's also now inactive.
Return total_cost.


reason we need two heap as max to be subtrqcted from min and after subtraction that max is changeg and even that can be min too

 */

import java.util.PriorityQueue;

public class allocateCost {

    // Represents one entry in a heap.
    //
    // We keep the machine's ID as well as the capacity that
    // was present when this entry was inserted into the heap.
    //
    // This is important because a machine's capacity can change.
    // The old heap entry then becomes "stale".
    static class Machine {
        int id;
        long capacity;

        Machine(int id, long capacity) {
            this.id = id;
            this.capacity = capacity;
        }
    }

    public static long allocateCost(int[] machines) {

        int n = machines.length;

        // currentCapacity[id] = the machine's CURRENT capacity.
        //
        // We use this array to determine whether a heap entry
        // is still valid or is stale.
        long[] currentCapacity = new long[n];

        // active[id] tells us whether the machine still has
        // positive capacity.
        //
        // Once a minimum machine is consumed, active[id] = false.
        boolean[] active = new boolean[n];

        /*
         * MAX HEAP
         *
         * Java's PriorityQueue is a MIN heap by default.
         * Therefore, we reverse the comparison so that the
         * machine with the LARGEST capacity appears first.
         */
        PriorityQueue<Machine> maxHeap =
                new PriorityQueue<>(
                        (a, b) -> Long.compare(b.capacity, a.capacity)
                );

        /*
         * MIN HEAP
         *
         * The machine with the SMALLEST capacity appears first.
         */
        PriorityQueue<Machine> minHeap =
                new PriorityQueue<>(
                        (a, b) -> Long.compare(a.capacity, b.capacity)
                );

        // Initially every machine is active.
        for (int i = 0; i < n; i++) {

            currentCapacity[i] = machines[i];
            active[i] = machines[i] > 0;

            // Put the same machine into both heaps.
            maxHeap.offer(new Machine(i, machines[i]));
            minHeap.offer(new Machine(i, machines[i]));
        }

        // Number of machines that currently have positive capacity.
        int activeMachines = n;

        // Total cost of all allocations.
        long totalCost = 0;

        /*
         * We stop when only ONE machine with positive capacity remains.
         *
         * At that point there is no valid pair of machines:
         * we need both a maximum and a minimum machine.
         */
        while (activeMachines > 1) {


            /*
             * Get the CURRENT maximum machine.
             *
             * There can be stale entries in the heap, so we keep
             * removing entries until we find one that represents
             * the machine's current state.
             */
            Machine maxMachine = getValidMax(maxHeap, currentCapacity, active);

            /*
             * Get the CURRENT minimum non-zero machine.
             *
             * Again, remove stale entries until we find a valid one.
             */
            Machine minMachine = getValidMin(minHeap, currentCapacity, active);


            int maxId = maxMachine.id;
            int minId = minMachine.id;

            long max = maxMachine.capacity;
            long min = minMachine.capacity;

            /*
             * Since activeMachines > 1, maxId and minId will be
             * different machines.
             *
             * Example:
             *
             * max = 10
             * min = 3
             *
             * Allocation cost:
             *
             *     10 + 3 = 13
             */
            totalCost += max + min;

            /*
             * The minimum machine is completely consumed.
             *
             * Example:
             *
             *     min machine: 3 -> 0
             */
            currentCapacity[minId] = 0;
            active[minId] = false;
            activeMachines--;

            /*
             * The maximum machine is NOT consumed completely.
             *
             * We subtract the minimum machine's capacity from it.
             *
             * Example:
             *
             *     max = 10
             *     min = 3
             *
             *     max becomes:
             *
             *     10 - 3 = 7
             */
            long newMaxCapacity = max - min;

            currentCapacity[maxId] = newMaxCapacity;

            /*
             * The old max-heap entry for maxId is now stale because
             * it contains the OLD capacity.
             *
             * Instead of trying to find and remove that old entry,
             * we simply insert a new entry with the updated capacity.
             *
             * Later, getValidMax() / getValidMin() will recognize
             * the old entry as stale.
             */
            if (newMaxCapacity > 0) {

                maxHeap.offer(
                        new Machine(maxId, newMaxCapacity)
                );

                minHeap.offer(
                        new Machine(maxId, newMaxCapacity)
                );
            }
        }

        return totalCost;
    }


    /*
     * Return the CURRENT maximum-capacity machine.
     *
     * Because we use lazy deletion, the top of the heap might
     * represent an OLD capacity.
     *
     * Example:
     *
     * Machine 0 originally had:
     *
     *     10
     *
     * Later it became:
     *
     *     7
     *
     * The max heap may still contain:
     *
     *     (machine 0, 10)   <-- stale
     *     (machine 0, 7)    <-- current
     *
     * We discard the stale entry.
     */
    private static Machine getValidMax(
            PriorityQueue<Machine> maxHeap,
            long[] currentCapacity,
            boolean[] active) {

        while (true) {

            Machine machine = maxHeap.poll();

            /*
             * An entry is valid only if:
             *
             * 1. The machine is still active.
             * 2. The capacity stored in the heap equals
             *    the machine's current capacity.
             */
            if (active[machine.id]
                    && machine.capacity == currentCapacity[machine.id]) {

                return machine;
            }

            /*
             * Otherwise this is a stale entry.
             * Just discard it and check the next one.
             */
        }
    }


    /*
     * Return the CURRENT minimum non-zero machine.
     *
     * Same lazy-deletion logic as the max heap.
     */
    private static Machine getValidMin(
            PriorityQueue<Machine> minheap,
            long[] currentCapacity,
            boolean[] active) {

        while (true) {

            Machine machine = minheap.poll();

            /*
             * The machine must:
             *
             * 1. Still be active.
             * 2. Have the same capacity in the heap as
             *    its current capacity.
             *
             * If either condition fails, this heap entry
             * is stale.
             */
            if (active[machine.id]
                    && machine.capacity == currentCapacity[machine.id]) {

                return machine;
            }
        }
    }
}

