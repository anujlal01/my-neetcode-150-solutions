package org.example.dynamic;

import java.util.*;

public class MaxProductContiguousAllDP {

    public static List<List<Integer>> findAllLIS(int[] nums) {
        int n = nums.length;
        int[] dp = new int[n];
        Arrays.fill(dp, 1);
        int max = 1;

        List<List<List<Integer>>> subseqs = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            List<List<Integer>> init = new ArrayList<>();
            init.add(new ArrayList<>(List.of(nums[i])));
            subseqs.add(init);
        }

        for (int i = 1; i < n; i++) {
            int best = 1;
            // pass 1: find best length at i
            for (int j = 0; j < i; j++) {
                if (nums[j] < nums[i]) {
                    best = Math.max(best, dp[j] + 1);
                }
            }
            dp[i] = best;
            max = Math.max(max, best);

            // pass 2: collect subsequences from j's that achieved best
            /*
            Array: [10, 9, 2, 5, 3, 7, 101, 18]
            Let's zoom into i=5, nums[5]=7 — this is where it gets interesting.

            State before pass 2 starts
            By this point we already know best = 3 (from pass 1).
            The subseqs built so far:
            subseqs[0] = [[10]]
            subseqs[1] = [[9]]
            subseqs[2] = [[2]]
            subseqs[3] = [[2,5]]
            subseqs[4] = [[2,3]]

            Now pass 2 runs — checking each j < 5
            j=0, nums[0]=10: 10 < 7? ❌ skip
            j=1, nums[1]=9: 9 < 7? ❌ skip
            j=2, nums[2]=2: 2 < 7? ✅ but dp[2]+1 = 1+1 = 2 == best(3)? ❌ skip — this path is too short
            j=3, nums[3]=5: 5 < 7? ✅ and dp[3]+1 = 2+1 = 3 == best(3)? ✅
            subseqs[3] = [[2,5]]
                → take [2,5], append 7 → [2,5,7]
                  extended = [[2,5,7]]
            j=4, nums[4]=3: 3 < 7? ✅ and dp[4]+1 = 2+1 = 3 == best(3)? ✅
            subseqs[4] = [[2,3]]
                    → take [2,3], append 7 → [2,3,7]
            extended = [[2,5,7], [2,3,7]]

            Result
                javasubseqs.set(5, extended);
                // subseqs[5] = [[2,5,7], [2,3,7]]
                Both paths that reached length 2 before index 5 got extended —
                that's the tie captured. The condition dp[j] + 1 == best is the key gate — it filters out j=2
                which could extend to 7 but would only give length 2, not the best length 3.
             */
            List<List<Integer>> extended = new ArrayList<>();
            for (int j = 0; j < i; j++) {
                if (nums[j] < nums[i] && dp[j] + 1 == best) {
                    for (List<Integer> seq : subseqs.get(j)) {
                        List<Integer> newSeq = new ArrayList<>(seq);
                        newSeq.add(nums[i]);
                        extended.add(newSeq);
                    }
                }
            }
            if (!extended.isEmpty()) subseqs.set(i, extended);
        }

        // gather all subsequences from indices that hit global max
        List<List<Integer>> result = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (dp[i] == max) result.addAll(subseqs.get(i));
        }

        return result;
    }

    public static void main(String[] args) {
        int[] nums = {10, 9, 2, 5, 3, 7, 101, 18};
        List<List<Integer>> result = findAllLIS(nums);
        System.out.println("All LIS:");
        for (List<Integer> seq : result) System.out.println(seq);
    }
}

