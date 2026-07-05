package org.example.graphs;

/*
There are a total of numCourses courses you have to take, labeled from 0 to numCourses - 1.
You are given an array prerequisites where prerequisites[i] = [ai, bi] indicates
that you must take course bi first if you want to take course ai.

For example, the pair [0, 1], indicates that to take course 0 you have to
first take course 1.
Return the ordering of courses you should take to finish all courses.
If there are many valid answers, return any of them. If it is impossible to finish all
courses, return an empty array.

Example 1:

Input: numCourses = 2, prerequisites = [[1,0]]
Output: [0,1]
Explanation: There are a total of 2 courses to take. To take course 1 you should have finished course 0. So the correct course order is [0,1].
Example 2:

Input: numCourses = 4, prerequisites = [[1,0],[2,0],[3,1],[3,2]]
Output: [0,2,1,3]
Explanation: There are a total of 4 courses to take. To take course 3 you should have finished both courses 1 and 2. Both courses 1 and 2 should be taken after you finished course 0.
So one correct course order is [0,1,2,3]. Another correct ordering is [0,2,1,3].
 */

import java.util.*;

public class CourseSchedule2 {
/*
You have numCourses courses (labeled 0 to n-1) and a list of prerequisite pairs [a, b] meaning "take b before a". Find a valid order to take all courses, or return [] if it's impossible (i.e. there's a cycle — course A requires B which requires A).
This is a classic topological sort problem on a directed graph.

The Algorithm — Kahn's Algorithm (BFS-based Topological Sort)
Core idea: A course with no prerequisites can be taken immediately.
Once you take it, it satisfies prerequisites for other courses, which may then become available.
Repeat until all courses are taken or you get stuck (cycle).
Key concept — In-degree: The number of prerequisites a course still needs before it can be taken.

1. Build the graph — adjacency list: b → [a1, a2, ...] (b unlocks these courses)
2. Compute in-degrees — count how many prerequisites each course has
3. Seed the queue — enqueue all courses with in-degree 0 (no prerequisites)
4. BFS loop — dequeue a course, add it to result, reduce neighbors' in-degrees; if any neighbor hits 0, enqueue it
5. Cycle check — if result has fewer than numCourses courses, a cycle exists → return []


 */


    public int[] findOrder(int numCourses, int[][] prerequisites) {

        // ----------------------------------------------------------------
        // STEP 1: Build the adjacency list (directed graph)
        //
        // We model this as a directed graph where an edge b → a means
        // "course b must be taken before course a".
        //
        // adj.get(b) contains all courses that become available once
        // course b is completed — i.e. b UNLOCKS those courses.


        //example: [B,A] [C,A] [D,B], [D,C]
        // B requires A, C requires A, D requires B and C
        // ----------------------------------------------------------------
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < numCourses; i++) {
            adj.add(new ArrayList<>());   // one empty list per course
        }

        // ----------------------------------------------------------------
        // STEP 2: Compute in-degrees
        //
        // In-degree of a course = number of prerequisites it still needs.
        // A course with in-degree 0 can be taken immediately — it has
        // no unmet dependencies.
        //
        // For each pair [a, b]:
        //   - Add directed edge b → a  (b unlocks a)
        //   - Increment in-degree of a (a now has one more prerequisite)
        // ----------------------------------------------------------------
        int[] inDegree = new int[numCourses];


        //this will make
        //A ->[B,C]
        //B -> [D]
        //C  -> D
        //A0,B1,C1,D2
        for (int[] pair : prerequisites) {
            int a = pair[0];   // course that requires a prerequisite
            int b = pair[1];   // the prerequisite course

            adj.get(b).add(a); // b → a: taking b unlocks a
            inDegree[a]++;     // a needs one more course before it

        }

        // ----------------------------------------------------------------
        // STEP 3: Seed the BFS queue with all courses that have
        //         in-degree 0 (no prerequisites — can be taken first)
        //
        // This is the "Kahn's Algorithm" starting point.
        // ----------------------------------------------------------------
        //FIFO
        Queue<Integer> queue = new LinkedList<>();

        for (int i = 0; i < numCourses; i++) {
            if (inDegree[i] == 0) {
                queue.offer(i);  // this course is immediately available
            }
        }

        // ----------------------------------------------------------------
        // STEP 4: Build the result array
        //
        // We'll fill this left-to-right as we process courses.
        // idx tracks the next insertion position.
        // ----------------------------------------------------------------
        int[] order = new int[numCourses];
        int idx = 0;

        // ----------------------------------------------------------------
        // STEP 5: Kahn's BFS — process courses one at a time
        //
        // Each iteration:
        //   1. Dequeue a course with in-degree 0 (safe to take now)
        //   2. Add it to the result ordering
        //   3. For each course it unlocks, reduce that course's in-degree
        //   4. If any neighbor's in-degree hits 0, enqueue it
        //
        // This simulates "taking" courses in topological order.
        // ----------------------------------------------------------------
        while (!queue.isEmpty()) {

            int course = queue.poll();  // take this course — all its prereqs are done
            order[idx++] = course;      // record it in our ordering

            // Notify every course that depended on this one
            for (int neighbor : adj.get(course)) {

                // One of neighbor's prerequisites (this course) is now satisfied
                inDegree[neighbor]--;

                // If all prerequisites for neighbor are now met, it's ready
                if (inDegree[neighbor] == 0) {
                    queue.offer(neighbor);
                }
            }
        }

        // ----------------------------------------------------------------
        // STEP 6: Cycle detection
        //
        // In a valid DAG (no cycles), Kahn's algorithm will process every
        // single course. If we processed fewer than numCourses courses,
        // some courses are stuck in a cycle — their in-degrees never
        // reached 0 because they're each waiting on each other forever.
        //
        // Example cycle: A requires B, B requires A → neither can start.
        // In this case, return an empty array.
        // ----------------------------------------------------------------
        if (idx != numCourses) {
            return new int[0];  // cycle detected — impossible to finish all courses
        }

        return order;
    }

    // ----------------------------------------------------------------
    // Test driver — validates both examples from the problem
    // ----------------------------------------------------------------
    public static void main(String[] args) {
        CourseSchedule2 sol = new CourseSchedule2();

        // Example 1: 2 courses, [1,0] means take 0 before 1
        int[] r1 = sol.findOrder(2, new int[][]{{1, 0}});
        System.out.println(java.util.Arrays.toString(r1)); // [0, 1]

        // Example 2: 4 courses, multiple prerequisites
        int[] r2 = sol.findOrder(4, new int[][]{{1, 0}, {2, 0}, {3, 1}, {3, 2}});
        System.out.println(java.util.Arrays.toString(r2)); // [0, 1, 2, 3] or [0, 2, 1, 3]

        // Cycle case: course 0 requires 1, course 1 requires 0
        int[] r3 = sol.findOrder(2, new int[][]{{0, 1}, {1, 0}});
        System.out.println(java.util.Arrays.toString(r3)); // []
    }
}


