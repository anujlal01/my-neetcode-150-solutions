package org.example.amazon;

/**
 * You have a lock with 4 circular dials, each dial showing a digit 0-9.
 * It starts at "0000". One "move" = turn exactly one dial by one step in either direction
 * (e.g. dial showing 1 can become 0 or 2; since it's circular, 9 can become 0, and 0 can become 9).
 * You want to reach a given target combination in the fewest moves possible.
 * <p>
 * Two catches:
 * <p>
 * There's a set of deadend combinations — if the lock ever lands on a deadend state,
 * it locks permanently and you can't turn any further from there (you must avoid ever stepping
 * onto one, including as your very first move from "0000").
 * If it's impossible to reach target without passing through a deadend, return -1.
 * <p>
 * <p>
 * 000
 * From 0000, we can turn one dial in either direction.
 * So there are 8 possible next states:
 * 1000   9000
 * 0100   0900
 * 0010   0090
 * 0001   0009
 * <p>
 * BFS explores states by distance:
 * <p>
 * Distance 0:
 * 0000
 * <p>
 * Distance 1:
 * 1000, 9000, 0100, 0900, 0010, 0090, 0001, 0009
 * <p>
 * Distance 2:
 * all states reachable in exactly 2 moves
 * <p>
 * Distance 3:
 * all states reachable in exactly 3 moves
 * <p>
 * ...
 * <p>
 * Therefore, the first time BFS reaches target, that is guaranteed to be the shortest path.
 * <p>
 * in the path ignore dead ends
 * in BFS, maintain visited state
 */

import java.util.*;

public class OpentheLock {

    public int openLock(String[] deadends, String target) {

        Set<String> dead = new HashSet<>(Arrays.asList(deadends));

        // Can't make any move if the starting state is a deadend
        if (dead.contains("0000")) {
            return -1;
        }

        Queue<String> queue = new LinkedList<>();
        Set<String> visited = new HashSet<>();

        queue.offer("0000");
        visited.add("0000");

        int moves = 0;

        // BFS: each level represents one additional move
        while (!queue.isEmpty()) {
            int size = queue.size();

            for (int i = 0; i < size; i++) {
                String current = queue.poll();

                if (current.equals(target)) {
                    return moves;
                }

                // Generate the 8 possible combinations from current
                for (String next : getNeighbors(current)) {

                    if (dead.contains(next) || visited.contains(next)) {
                        continue;
                    }

                    visited.add(next);
                    queue.offer(next);
                }
            }

            moves++;
        }

        return -1;
    }

    private List<String> getNeighbors(String current) {
        List<String> neighbors = new ArrayList<>();

        for (int i = 0; i < 4; i++) {

            // Forward move: start from original state
            char[] chars = current.toCharArray();
            chars[i] = (char) ('0' + (chars[i] - '0' + 1) % 10);
            neighbors.add(new String(chars));

            // Backward move: again start from original state
            chars = current.toCharArray();
            chars[i] = (char) ('0' + (chars[i] - '0' + 9) % 10);
            neighbors.add(new String(chars));
        }

        return neighbors;
    }
}

