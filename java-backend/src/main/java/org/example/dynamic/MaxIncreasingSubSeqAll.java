package org.example.dynamic;

/*
LeetCode 300 — Longest Increasing Subsequence (LIS).  but this one return all paths not just count.
or nums = [10, 9, 2, 5, 3, 7, 101, 18], the answer is length 4,
 and there are multiple valid subsequences: [2,5,7,101], [2,5,7,18], [2,3,7,101], [2,3,7,18].

 */

import java.util.*;

public class MaxIncreasingSubSeqAll {

    /*

    STEP 1 — Fill dp[]
dp[i] = length of the longest increasing subsequence ending at index i.
Every element alone is a subsequence of length 1, so initialize all to 1.
index:   0   1   2   3   4   5   6   7
nums:   10   9   2   5   3   7  101  18
dp:      1   1   1   1   1   1    1   1   ← initial
Now run the two nested loops — for each i, look back at all j < i:

as done in MaxIncreasingSubSeq
Final dp[]:
index:   0   1   2   3   4   5   6   7
nums:   10   9   2   5   3   7  101  18
dp:      1   1   1   2   2   3    4   4
maxLen = 4

STEP 2 — Build the DAG (optimal edges only)
An edge j → i exists only when two conditions are both true:

nums[j] < nums[i] (increasing)
dp[i] == dp[j] + 1 (it's an optimal step — no shortcuts, no skips)

This second condition is the key. It prunes all non-optimal connections so DFS never wastes time on dead ends.
Check all pairs j < i:

j=2(val=2) → i=3(val=5):  2<5 ✓  dp[3]=2 == dp[2]+1=2 ✓  ADD edge 2→3
j=2(val=2) → i=4(val=3):  2<3 ✓  dp[4]=2 == dp[2]+1=2 ✓  ADD edge 2→4
j=2(val=2) → i=5(val=7):  2<7 ✓  dp[5]=3 == dp[2]+1=2? NO (3≠2) SKIP
j=3(val=5) → i=5(val=7):  5<7 ✓  dp[5]=3 == dp[3]+1=3 ✓  ADD edge 3→5
j=4(val=3) → i=5(val=7):  3<7 ✓  dp[5]=3 == dp[4]+1=3 ✓  ADD edge 4→5
j=5(val=7) → i=6(val=101):7<101✓ dp[6]=4 == dp[5]+1=4 ✓  ADD edge 5→6
j=5(val=7) → i=7(val=18): 7<18 ✓ dp[7]=4 === dp[5]+1=4 ✓  ADD edge 5→7

(all other pairs either fail the nums[j]<nums[i] check
 or the dp[i]==dp[j]+1 check — skip them)

 DAG adjacency list:
node 2 (val=2)   → [3, 4]
node 3 (val=5)   → [5]
node 4 (val=3)   → [5]
node 5 (val=7)   → [6, 7]
node 6 (val=101) → []
node 7 (val=18)  → []
Visually:
  2(val=2) ──→ 3(val=5) ──→ 5(val=7) ──→ 6(val=101)
       │                         │
       └──→ 4(val=3) ──→ 5(val=7)└──→ 7(val=18)

STEP3
DFS to collect all paths
Start only from nodes where dp[i] == 1. Those are the valid heads — no element before t
hem can extend into a max LIS.
From the dp[] array, nodes with dp=1 are: 0(val=10), 1(val=9), 2(val=2).
But nodes 0 and 1 have no outgoing edges in the DAG (10 and 9 can't start any length-4 path),
so their DFS immediately hits a dead end before reaching maxLen=4. Only node 2 produces results.

Final Result
[2, 5, 7, 101]
[2, 5, 7, 18]
[2, 3, 7, 101]
[2, 3, 7, 18]

     */

    // TIME:  O(n^2) for DP + O(n^2) for DAG build + O(n * 2^n) worst case DFS (all paths)
    //        In practice DFS is much cheaper because dp[] prunes non-optimal branches
    //        Dominant term: O(n^2) for setup, O(L * K) for DFS where L=LIS length, K=count of LIS
    // SPACE: O(n^2) for adjacency list + O(L) recursion stack + O(L * K) for result
    public static List<List<Integer>> findAllLIS(int[] nums) {
        int n = nums.length;
        int[] dp = new int[n];
        Arrays.fill(dp, 1);
        int maxLen = 1;

        // Step 1: fill dp[] — dp[i] = length of LIS ending at index i
        // Also build adjacency list: edge j->i if nums[j] < nums[i] and dp[i] was set from dp[j]
        List<List<Integer>> adjList = new ArrayList<>();
        for (int i = 0; i < n; i++) adjList.add(new ArrayList<>());

        for (int i = 1; i < n; i++) {
            for (int j = 0; j < i; j++) {
                if (nums[j] < nums[i]) {
                    dp[i] = Math.max(dp[i], dp[j] + 1);
                }
            }
            maxLen = Math.max(maxLen, dp[i]);
        }

        // Step 2: build clean DAG — only keep edges that lie on an optimal path
        // Edge j->i is optimal iff dp[i] == dp[j] + 1
        for (int i = 1; i < n; i++) {
            for (int j = 0; j < i; j++) {
                if (nums[j] < nums[i] && dp[i] == dp[j] + 1) {
                    adjList.get(j).add(i);
                }
            }
        }

        // Step 3: DFS from every node that starts an optimal path (dp[i] == 1 is not enough;
        // we only start from nodes whose dp value is 1, meaning no valid predecessor)
        List<List<Integer>> result = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (dp[i] == 1) {  // valid head: no smaller element precedes it that improves dp
                List<Integer> path = new ArrayList<>();
                path.add(nums[i]);
                dfs(i, nums, dp, adjList, path, result, maxLen);
            }
        }

        return result;
    }

    // DFS: follow only optimal edges, collect path when dp[node] == maxLen
    private static void dfs(int node, int[] nums, int[] dp,
                            List<List<Integer>> adjList,
                            List<Integer> path,
                            List<List<Integer>> result,
                            int maxLen) {
        if (dp[node] == maxLen) {      // reached full LIS length — record it
            result.add(new ArrayList<>(path));
            return;
        }

        for (int neighbor : adjList.get(node)) {
            // adjList already contains only optimal edges, so no extra check needed
            path.add(nums[neighbor]);
            dfs(neighbor, nums, dp, adjList, path, result, maxLen);
            path.remove(path.size() - 1); // backtrack
        }
    }

    public static void main(String[] args) {
        int[] nums = {10, 9, 2, 5, 3, 7, 101, 18};
        List<List<Integer>> result = findAllLIS(nums);
        System.out.println("All LIS:");
        for (List<Integer> seq : result) {
            System.out.println(seq);
        }
        // Output:
        // [2, 5, 7, 101]
        // [2, 5, 7, 18]
        // [2, 3, 7, 101]
        // [2, 3, 7, 18]
    }
}

