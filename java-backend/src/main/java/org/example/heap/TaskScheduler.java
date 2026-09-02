package org.example.heap;

import java.util.Arrays;

/*
Given a characters array tasks, representing the tasks a CPU needs to do, where each letter
represents a different task. Tasks could be done in any order. Each task is done in one unit of time.
For each unit of time, the CPU could complete either one task or just be idle.

However, there is a non-negative integer n that represents the cooldown period between two same tasks
(the same letter in the array), that is that there must be at least n units of time between any
two same tasks.

Return the least number of units of times that the CPU will take to finish all the given tasks.

Example 1:

Input: tasks = ["A","A","A","B","B","B"], n = 2
Output: 8
Explanation:
A -> B -> idle -> A -> B -> idle -> A -> B
There is at least 2 units of time between any two same tasks.
Example 2:

Input: tasks = ["A","A","A","B","B","B"], n = 0
Output: 6


Example 3:
Input: tasks = ["A","A","A","A","A","A","B","C","D","E","F","G"], n = 2
Output: 16
Explanation:
One possible solution is
A -> B -> C -> A -> D -> E -> A -> F -> G -> A -> idle -> idle -> A -> idle -> idle -> A
 */
public class TaskScheduler {
/*
The task with the highest frequency determines the structure of the schedule.

Let:

maxFreq = maximum frequency of any task
maxCount = number of tasks that have this max frequency

The minimum time is:
max(total tasks,(maxFreq−1)⋅(n+1)+maxCount)

Think of the most frequent task (say A) as creating frames:

A _ _ | A _ _ | A _ _
There are maxFreq - 1 gaps
Each gap must be of size n
So each block = (n + 1) length (task + cooldown slots)

Then:

Fill these slots with other tasks
If not enough tasks → we must insert idle

example1
tasks = [A, A, A, B, B, B], n = 2
A = 3, B = 3
maxFreq = 3
maxCount = 2   (A and B)

(maxFreq−1)⋅(n+1)+maxCount
(3−1)⋅(2+1)+2=2⋅3+2=8

example2
tasks = [A,A,A,A,A,A,B,C,D,E,F,G], n = 2

A = 6
others = 6 tasks
maxFreq = 6
maxCount = 1
(maxFreq−1)⋅(n+1)+maxCount
(6−1)(2+1)+1=5⋅3+1=16
 */

    public int leastInterval(char[] tasks, int n) {
        int[] freq = new int[26];

        for (char task : tasks) {
            freq[task - 'A']++;
        }

        Arrays.sort(freq);

        int maxFreq = freq[25];
        int maxCount = 0;

        // count how many tasks have max frequency
        for (int i = 25; i >= 0; i--) {
            if (freq[i] == maxFreq) {
                maxCount++;
            } else {
                break;
            }
        }

        int result = (maxFreq - 1) * (n + 1) + maxCount;

        return Math.max(tasks.length, result);
    }
}


