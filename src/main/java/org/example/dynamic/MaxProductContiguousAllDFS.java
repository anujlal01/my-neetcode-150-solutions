package org.example.dynamic;


import java.util.*;

public class MaxProductContiguousAllDFS {

    /*
    Try every index as a starting point
    From each start, look forward for all valid extensions (nums[j] > nums[curr])
    Recurse into each valid extension, building the path
    At every point, check if current path length beats or ties maxLen
    Backtrack after each recursive call to explore other branches
     */

    static int maxLen = 0;
    static List<List<Integer>> result = new ArrayList<>();

    public static List<List<Integer>> findMaxProductContiguousDFS(int[] nums) {
        maxLen = 0;
        result = new ArrayList<>();

        for (int i = 0; i < nums.length; i++) {
            List<Integer> path = new ArrayList<>();
            path.add(nums[i]);
            dfs(nums, i, path);
        }

        return result;
    }

    private static void dfs(int[] nums, int curr, List<Integer> path) {
        // check if current path beats or ties maxLen
        if (path.size() > maxLen) {
            maxLen = path.size();
            result.clear();
            result.add(new ArrayList<>(path));
        } else if (path.size() == maxLen) {
            result.add(new ArrayList<>(path));
        }

        // try extending forward
        for (int next = curr + 1; next < nums.length; next++) {
            if (nums[next] > nums[curr]) {
                path.add(nums[next]);
                dfs(nums, next, path);
                path.remove(path.size() - 1); // backtrack
            }
        }
    }


    /**   j=        0   1  2  3  4  5   6   7
     *int[] nums = {10, 9, 2, 5, 3, 7, 101, 18};
     === Start i=0, nums=10, path=[10] ===
     len=1, maxLen=0 → new max! maxLen=1, result=[[10]]
     look forward:
     j=1 nums=9  < 10 ❌
     j=2 nums=2  < 10 ❌
     j=3 nums=5  < 10 ❌
     j=4 nums=3  < 10 ❌
     j=5 nums=7  < 10 ❌
     j=6 nums=101 > 10 ✅ → path=[10,101]
     len=2 > maxLen=1 → new max! maxLen=2, result=[[10,101]]
     look forward from j=6:
     j=7 nums=18 < 101 ❌
     no extensions → backtrack → path=[10]
     j=7 nums=18 > 10 ✅ → path=[10,18]
     len=2 == maxLen=2 → tie! result=[[10,101],[10,18]]
     look forward from j=7: nothing ahead → backtrack → path=[10]

     === Start i=1, nums=9, path=[9] ===
     len=1 < maxLen=2 → no update
     look forward:
     j=6 nums=101 > 9 ✅ → path=[9,101]
     len=2 == maxLen=2 → tie! result=[[10,101],[10,18],[9,101]]
     backtrack → path=[9]
     j=7 nums=18 > 9 ✅ → path=[9,18]
     len=2 == maxLen=2 → tie! result=[...,[9,18]]
     backtrack → path=[9]

     === Start i=2, nums=2, path=[2] ===
     len=1 < maxLen=2 → no update
     look forward:
     j=3 nums=5 > 2 ✅ → path=[2,5]
     len=2 == maxLen=2 → tie! result=[...,[2,5]]
     look forward from j=3:
     j=5 nums=7 > 5 ✅ → path=[2,5,7]
     len=3 > maxLen=2 → new max! maxLen=3, result=[[2,5,7]]
     look forward from j=5:
     j=6 nums=101 > 7 ✅ → path=[2,5,7,101]
     len=4 > maxLen=3 → new max! maxLen=4, result=[[2,5,7,101]]
     look forward from j=6:
     j=7 nums=18 < 101 ❌
     backtrack → path=[2,5,7]
     j=7 nums=18 > 7 ✅ → path=[2,5,7,18]
     len=4 == maxLen=4 → tie! result=[[2,5,7,101],[2,5,7,18]]
     backtrack → path=[2,5,7]
     backtrack → path=[2,5]
     j=6 nums=101 > 5 ✅ → path=[2,5,101]
     len=3 < maxLen=4 → no update
     backtrack → path=[2,5]
     j=7 nums=18 > 5 ✅ → path=[2,5,18]
     len=3 < maxLen=4 → no update
     backtrack → path=[2,5]
     backtrack → path=[2]

     j=4 nums=3 > 2 ✅ → path=[2,3]
     len=2 < maxLen=4 → no update
     look forward from j=4:
     j=5 nums=7 > 3 ✅ → path=[2,3,7]
     len=3 < maxLen=4 → no update
     look forward from j=5:
     j=6 nums=101 > 7 ✅ → path=[2,3,7,101]
     len=4 == maxLen=4 → tie! result=[[2,5,7,101],[2,5,7,18],[2,3,7,101]]
     backtrack → path=[2,3,7]
     j=7 nums=18 > 7 ✅ → path=[2,3,7,18]
     len=4 == maxLen=4 → tie! result=[[2,5,7,101],[2,5,7,18],[2,3,7,101],[2,3,7,18]]
     backtrack → path=[2,3,7]
     backtrack → path=[2,3]
     j=6 nums=101 > 3 ✅ → path=[2,3,101]
     len=3 < maxLen=4 → no update
     backtrack → path=[2,3]
     j=7 nums=18 > 3 ✅ → path=[2,3,18]
     len=3 < maxLen=4 → no update
     backtrack → path=[2,3]
     backtrack → path=[2]

     j=5 nums=7 > 2 ✅ → path=[2,7]
     len=2 < maxLen=4 → no update
     ... (all branches from here give len<=3, skip)

     j=6 nums=101 > 2 ✅ → path=[2,101]
     len=2 < maxLen=4 → no update

     j=7 nums=18 > 2 ✅ → path=[2,18]
     len=2 < maxLen=4 → no update

     === Start i=3,4,5,6,7 ===
     All paths from here are shorter than maxLen=4 → nothing new added
     */
    public static void main(String[] args) {
        int[] nums = {10, 9, 2, 5, 3, 7, 101, 18};
        List<List<Integer>> result = findMaxProductContiguousDFS(nums);
        System.out.println("All LIS:");
        for (List<Integer> seq : result) {
            System.out.println(seq);
        }
    }
}
