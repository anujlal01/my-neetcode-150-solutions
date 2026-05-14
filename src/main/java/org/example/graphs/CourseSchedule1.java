package org.example.graphs;

import java.util.*;

//see alog in CourseSchedule2
//The only real difference from findOrder is the last line — instead of checking idx != numCourses
// and returning an array, you just return count == numCourses as a boolean.
public class CourseSchedule1 {

    public boolean canFinish(int numCourses, int[][] prerequisites) {

        // Build adjacency list and in-degree array (identical to before)
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < numCourses; i++) {
            adj.add(new ArrayList<>());
        }

        int[] inDegree = new int[numCourses];
        for (int[] pair : prerequisites) {
            int a = pair[0];
            int b = pair[1];
            adj.get(b).add(a);
            inDegree[a]++;
        }

        // Seed queue with all courses that have no prerequisites
        Queue<Integer> queue = new LinkedList<>();
        for (int i = 0; i < numCourses; i++) {
            if (inDegree[i] == 0) queue.offer(i);
        }

        // BFS — process courses, reduce neighbor in-degrees
        int count = 0;
        while (!queue.isEmpty()) {
            int course = queue.poll();
            count++;
            for (int neighbor : adj.get(course)) {
                if (--inDegree[neighbor] == 0) {
                    queue.offer(neighbor);
                }
            }
        }

        // If we processed every course, no cycle exists → can finish
        return count == numCourses;
    }
}
