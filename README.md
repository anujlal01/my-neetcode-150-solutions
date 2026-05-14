# NeetCode 150 — Java Solutions

A complete collection of NeetCode 150 problem solutions implemented
in Java 21, organized by topic. Each solution includes JUnit 5 tests
covering happy path, edge cases, and boundary conditions.

**Language:** Java 21
**Build:** Maven
**Tests:** JUnit 5 (414 tests across ~138 test classes)

## How to run

```bash
# Run all tests
mvn test

# Run tests for one package
mvn test -Dtest="org.example.ArraysAndHashing.*Test"

# Compile only
mvn compile
```

## Packages

### ArraysAndHashing
Classic array and hash map problems. Covers duplicate detection, anagram grouping, top-K frequency counting, prefix products, and encoding/decoding. Uses HashMap, HashSet, and bucket sort as primary data structures.

| File | Description |
|------|-------------|
| TwoSum.java | Find two indices whose values sum to a target using a HashMap for O(n) lookup |
| containsDuplicate.java | Detect duplicate values in an array using a HashSet |
| validAnagram.java | Check if two strings are anagrams by comparing character frequency maps |
| groupAnagrams.java | Group strings that are anagrams of each other by their sorted-key signature |
| TopKFrequentElements.java | Return the k most frequent elements using a bucket sort approach |
| productOfArrayExceptSelf.java | Compute prefix/suffix products without division in O(n) |
| EncodeDecodeStrings.java | Encode a list of strings to a single string and decode it back using length-prefix encoding |
| LongestConsequetiveSeqInArray.java | Find the longest consecutive integer sequence in O(n) using a HashSet |
| ValidSoduku.java | Validate a 9x9 Sudoku board using sets for rows, columns, and 3x3 boxes |

### twopointers
Problems solved by maintaining two pointer indices to eliminate nested loops. Covers palindrome checking, three-sum, and water container problems.

| File | Description |
|------|-------------|
| validPalendrome.java | Check if a string is a palindrome ignoring non-alphanumeric characters |
| SumThree.java | Find all unique triplets that sum to zero using sorted array + two pointers |
| containeWithMostWater.java | Maximize water container area by shrinking from the shorter side |
| WaterStorage.java | Compute total water trapped between elevation bars (trapping rain water) |

### slidingwindow
Fixed and variable-size window techniques for substring and subarray problems.

| File | Description |
|------|-------------|
| besttimestock.java | Find the maximum profit from a single buy-sell transaction |
| longestsubstring.java | Longest substring without repeating characters using a sliding window |
| LongestRepeatingSubstring.java | Longest substring after replacing at most k characters using character frequency |
| MinimumWindowSubstring.java | Smallest window in s containing all characters of t using two pointers |
| SlidingWindowMaximum.java | Maximum value in each sliding window of size k using a monotonic deque |

### stack
Monotonic stack, min-stack, and expression evaluation patterns.

| File | Description |
|------|-------------|
| ValidParenthesis.java | Check if a bracket string is valid using a stack |
| MinStack.java | Stack that supports O(1) getMin() by tracking minimums in a parallel stack |
| AritmaticPolishEvaluation.java | Evaluate a Reverse Polish Notation expression |
| NextHotTemp.java | Find days until a warmer temperature using a monotonic decreasing stack |
| CarfleetGroup.java | Count distinct car fleets that reach a destination using a stack |
| LargestRectangleHistogram.java | Find the largest rectangle in a histogram using a monotonic stack |

### BinarySearch
Binary search on sorted arrays, rotated arrays, and the answer space.

| File | Description |
|------|-------------|
| BinarySearch.java | Classic binary search on a sorted integer array |
| KokoEatingBanana.java | Minimum eating speed to finish all bananas in h hours (binary search on speed) |
| MinInRotaedSortedArray.java | Find the minimum element in a rotated sorted array |
| rotatedArraySearch.java | Search for a target in a rotated sorted array |
| SearchInSortedMatrix.java | Search a value in a row/column sorted 2D matrix |
| TimeBaseKVStore.java | Key-value store with timestamps; binary search for the latest value at or before t |
| MedianOfTwoSortedArray.java | Find the median of two sorted arrays in O(log(min(m,n))) |

### LinkedList
Linked list manipulation, cycle detection, LRU cache, and merge problems.

| File | Description |
|------|-------------|
| ReverseLinkedList.java | Reverse a singly linked list iteratively and recursively |
| MergeTwoLinkList.java | Merge two sorted linked lists into one sorted list |
| ReorderList.java | Reorder list to L0→Ln→L1→Ln-1→... in-place |
| RemoveNthNodeFromEnd.java | Remove the nth node from the end using fast/slow pointer gap |
| LinedListCycle.java | Detect a cycle in a linked list using Floyd's algorithm |
| MergeKSortedListWithMinHeap.java | Merge k sorted linked lists using a min-heap |
| MergeKSortedListNoHeap.java | Merge k sorted lists by iterative pairwise merging |
| AddTwoNumbersReverseOrder.java | Add two numbers stored as reversed linked lists |
| DeepCopyList.java | Deep copy a linked list with random pointers using a HashMap |
| FindDuplicateNumber.java | Find the duplicate in an array of n+1 integers using Floyd's cycle detection |
| lruCache.java | LRU cache implemented with a doubly linked list and HashMap |
| lruCacheSegmented.java | LRU cache with multiple segments for concurrent access patterns |
| ReversNodesinKGroup.java | Reverse nodes in groups of k in a linked list |

### tree
Binary tree traversal, construction, path problems, and BST validation.

| File | Description |
|------|-------------|
| InvertBinaryTree.java | Invert a binary tree by swapping left and right children recursively |
| MaxSumPath.java | Find the maximum path sum through any path in a binary tree |
| DepthOfTree.java | Compute maximum depth of a binary tree using DFS/BFS |
| DiameterOfATree.java | Find the diameter (longest path between any two nodes) of a binary tree |
| IsTreeBalanced.java | Check if a binary tree is height-balanced |
| SameTree.java | Determine if two binary trees are structurally identical with same values |
| subtree.java | Check if one binary tree is a subtree of another |
| LowestCommonAncestor.java | Find the lowest common ancestor of two nodes in a BST |
| CountOfGoodNodes.java | Count nodes where no ancestor has a greater value |
| ValidateBinarySearch.java | Validate whether a binary tree is a valid BST using min/max bounds |
| KthSmallestElementInBST.java | Find the kth smallest element in a BST via in-order traversal |
| ConstructBinaryTree.java | Build a binary tree from preorder and inorder traversal arrays |
| SerializeAndDeserializeBinaryTree.java | Encode a binary tree to a string and reconstruct it using BFS |
| MinDepth.java | Find the minimum depth (root to nearest leaf) using DFS or BFS |
| traversal/ | In-order, pre-order, post-order, and level-order traversal implementations |

### trie
Prefix tree for efficient string search and pattern matching.

| File | Description |
|------|-------------|
| Trie.java | Trie with insert, search, and startsWith operations |
| AddAndSearch.java | Trie-based data structure that supports wildcard '.' pattern search |

### heap
Priority queue and heap-based problems including top-K and median tracking.

| File | Description |
|------|-------------|
| KclosestPointToOrigin.java | Return k points closest to the origin using a max-heap |
| kthlargestElementInaStream.java | Streaming kth largest element using a min-heap of size k |
| LastStoneWeight.java | Simulate stone smashing using a max-heap |
| laststoneweightwithHeap.java | Alternative max-heap implementation for last stone weight |
| MedianFromDataStream.java | Track running median using a max-heap and min-heap pair |
| TaskScheduler.java | Minimum intervals to schedule tasks with cooldown using a greedy + heap approach |

### intervals
Interval overlap, merging, and scheduling problems.

| File | Description |
|------|-------------|
| InsertInterval.java | Insert a new interval into a sorted list and merge overlaps |
| MergeIntervals.java | Merge all overlapping intervals in a list |
| RemoveOverlapIntervals.java | Minimum number of intervals to remove to make the rest non-overlapping |
| MeetingOverlap.java | Determine if a person can attend all meetings without overlap |
| MeetingOverlap2.java | Minimum number of conference rooms required for all meetings |

### greedy
Greedy decision-making for jump games, gas stations, subarray problems.

| File | Description |
|------|-------------|
| jumpGame.java | Determine if you can reach the last index given jump lengths |
| JumpGame2.java | Minimum jumps to reach the last index using greedy window expansion |
| GasStaionRun.java | Find the starting gas station to complete the circuit |
| HandOfStraights.java | Check if cards can be rearranged into consecutive groups using a TreeMap |
| maxSubarray.java | Maximum subarray sum using Kadane's algorithm |
| validParenthesis.java | Validate parenthesis string with wildcards using a low/high range |

### backtracking
Exhaustive search with pruning for permutations, combinations, and board problems.

| File | Description |
|------|-------------|
| GenerateParenthesis.java | Generate all valid parenthesis combinations of length 2n |
| LetterCombinations.java | All letter combinations for a phone number digit string |
| Nqueens.java | All valid N-Queens placements on an N×N board |
| wordSearchInMatrix.java | Search for a word in a character grid using DFS with backtracking |
| allPalindonepartitions.java | Partition a string into all possible palindrome substrings |
| combinationSumWithReuse.java | All combinations that sum to a target, allowing element reuse |
| permutation.java | Generate all permutations of a list of integers |
| subset_78.java | Generate the power set (all subsets) of a list |

### graphs
BFS/DFS graph traversal, topological sort, union-find, and flood fill problems.

| File | Description |
|------|-------------|
| NumberOfIslands.java | Count connected land regions in a binary grid using DFS |
| MaxAreaOfIsland.java | Find the largest island area in a binary grid |
| CloneGraph.java | Deep copy an undirected graph using DFS and a HashMap |
| WallsAndGates.java | Fill rooms with distance to nearest gate using multi-source BFS |
| rottenOrangesMinute.java | Minimum minutes for all oranges to rot using multi-source BFS |
| PacificAtlanticWaterFlow.java | Find cells that can flow to both Pacific and Atlantic oceans |
| SurroundedRegions.java | Capture all 'O' regions not connected to the border |
| CourseSchedule1.java | Detect if a course prerequisite graph has a cycle |
| CourseSchedule2.java | Return a valid course order using topological sort |
| GraphValidTree.java | Check if an undirected graph forms a valid tree |
| ConnectedComponent.java | Count connected components using union-find |
| WordLadder.java | Shortest transformation sequence between two words using BFS |
| RedundantEdgeCausingCycle.java | Find the edge that creates a cycle in an undirected graph |

### advancegraph
Dijkstra, Bellman-Ford, Prim's, and K-stops shortest path algorithms.

| File | Description |
|------|-------------|
| ShortestDistance.java | Network delay time using Dijkstra's algorithm with a priority queue |
| ChepaestFlightwithKStops.java | Cheapest flight price with at most k stops using Bellman-Ford |
| MinCostToConnectAllPoints.java | Minimum spanning tree cost using Prim's algorithm |

### dynamic
Dynamic programming for 1D/2D problems, knapsack variants, and path counting.

| File | Description |
|------|-------------|
| climbingStairs.java | Count ways to climb n stairs (1 or 2 steps) — Fibonacci-style DP |
| minClimbingCost.java | Minimum cost to reach the top of stairs (min cost climbing stairs) |
| HouseRobber.java | Maximum amount to rob from non-adjacent houses |
| HouseRobber2.java | House robber variant with circular arrangement |
| maxProfitStocks.java | Maximum stock profit with at most one transaction |
| biggestPalindrome.java | Longest palindromic substring and count of palindromic substrings |
| CoinChange.java | Minimum coins to make an amount using unbounded knapsack |
| CoinChange2.java | Number of ways to make an amount using given coins |
| MaxIncreasingSubSeq.java | Longest Increasing Subsequence length using patience sorting |
| longestCommonSubsequenceDP.java | Longest Common Subsequence length using 2D DP table |
| longestCommonSubsequencePathDFS.java | LCS with full sequence reconstruction using DFS and memoization |
| EditDistance.java | Minimum edit distance (Levenshtein) between two strings |
| PartitionEqualSubsetSum.java | Partition array into two equal-sum subsets using 0/1 knapsack |
| WordBreak.java | Determine if a string can be segmented into dictionary words |
| wordbreakWithAllPartitions.java | All possible word break sentences using backtracking + memoization |
| decodeways.java | Count ways to decode a digit string into letters |
| MatrixPath.java | Count unique paths in a grid from top-left to bottom-right |
| MatrixAllPaths.java | Enumerate all unique paths in a grid using DFS |
| longestIncreasingPathInMatrix.java | Longest strictly increasing path in a matrix using DFS + memoization |
| MaxProductContiguousSubarray.java | Maximum product subarray using tracking of min/max products |
| MaxProductContiguousAllDP.java | All contiguous subarrays achieving the maximum product (DP) |
| MaxProductContiguousAllDFS.java | All max-product subarrays enumerated via DFS |

### BitManipulation
Bit-level operations for missing numbers, single number, power of two, and integer sum.

| File | Description |
|------|-------------|
| SingleNumber.java | Find the single non-duplicate number using XOR |
| missingNumber.java | Find the missing number in [0..n] using XOR or Gauss formula |
| CountNumberOfSetBits.java | Count set bits in an integer using Brian Kernighan's trick |
| CountBitsInEachNumber.java | Count set bits for every number from 0 to n using DP |
| ReverseBits.java | Reverse the bits of a 32-bit unsigned integer |
| SumOfTwoIntegers.java | Add two integers without using + or - using bit manipulation |

### MathOrGeometry
Numeric and matrix geometry problems.

| File | Description |
|------|-------------|
| happyNumber.java | Determine if a number eventually reaches 1 under digit-square-sum iteration |
| MultiplyStrings.java | Multiply two large numbers represented as strings |
| plusOne.java | Increment a number represented as a digit array |
| PowerXn.java | Compute x^n using fast exponentiation (binary exponentiation) |
| RotateImage.java | Rotate an N×N matrix 90 degrees clockwise in-place |
| setMatrixZeros.java | Zero out entire rows/columns for each zero found in a matrix |
| SpiralMatrix.java | Return elements of a matrix in spiral order |

### miscDSA
Advanced data structures: Fenwick tree, segment tree, union-find, BFS, KMP, and Bellman-Ford.

| File | Description |
|------|-------------|
| FenWickTreeForPrefixSum.java | Fenwick (Binary Indexed) Tree for O(log n) prefix sum queries and point updates |
| FenWickTreeForPrefixSum2D.java | 2D Fenwick Tree for range sum queries on a matrix |
| SegmentTree.java | Segment tree supporting O(log n) range sum queries and point updates |
| UnionFind.java | Union-Find (Disjoint Set Union) with path compression and union by rank |
| KMPStringMatching.java | KMP pattern matching for O(n+m) substring search |
| MinObstacle.java | Minimum obstacles to remove to reach bottom-right using 0-1 BFS (deque) |
| BFSInGraph.java | Generic BFS traversal on an adjacency list graph |
| SingleSourceShortestPathBellmanford.java | Bellman-Ford algorithm for shortest paths with negative edge weights |

## Test Coverage

| Package | Classes | Tests |
|---------|---------|-------|
| ArraysAndHashing | 9 | 27 |
| twopointers | 4 | 12 |
| slidingwindow | 5 | 15 |
| stack | 6 | 18 |
| BinarySearch | 7 | 21 |
| LinkedList | 13 | 39 |
| tree | 18 | 54 |
| trie | 2 | 6 |
| heap | 6 | 18 |
| intervals | 5 | 15 |
| greedy | 6 | 18 |
| backtracking | 4 | 12 |
| graphs | 12 | 36 |
| advancegraph | 3 | 9 |
| dynamic | 20 | 60 |
| BitManipulation | 6 | 18 |
| MathOrGeometry | 7 | 21 |
| miscDSA | 5 | 15 |
| **Total** | **~138** | **414** |
