package org.example.miscDSA;

/*
Union-Find — Complete Summary

What Problem Does It Solve
You have a collection of elements. You need to answer two questions repeatedly and fast:

Are these two elements in the same group?
Merge these two groups together.

It cannot tell you relationships within a group (who is whose parent, what path connects two nodes). It only answers same group or not.

Core Operations
Initialize
Every element starts as its own group, pointing to itself. Rank = 0 for everyone.
elements: 0  1  2  3  4
parent:   0  1  2  3  4
rank:     0  0  0  0  0
Find(x)
Follow parent pointers up until you reach the root (node that points to itself).
With path compression, every node you visited on the way up gets rewired to point directly to the root.
Before Find(C):   A → A
                  B → A
                  C → B

After Find(C):    A → A
                  B → A   ← unchanged
                  C → A   ← shortcut added
C→B relationship is gone, but that's fine — Union-Find never needs it.
Union(x, y)
Find the root of x and root of y. If same root, already in same group, do nothing.
Otherwise merge by rank rules below.

Merging Logic — Union by Rank
Rank = approximate height of the tree. Goal is always to keep the tree as
flat as possible.

Case 1 — Different ranks → attach lower rank under higher rank, NO bump
A (rank=2)        B (rank=1)
Attach B under A. A's height doesn't change — B just tucks in at an existing level. Rank[A] stays 2.
    A (rank=2)
   /|
  ... B

Case 2 — Same rank → attach either way, BUMP the new root by 1
A (rank=1)        B (rank=1)
Attach B under A. Now A is one level taller than it was before — the merge
genuinely increased the height. So rank[A] bumps to 2.
    A (rank=2)
   /|
  ... B
The rule in one line:

Bump rank only when two equal-rank trees merge, because that is the only time
the resulting tree is taller than either input.


What Find(x) Cares About vs What It Doesn't
Question                                Does Union-Find answer it?
Are A and C in the same group?          ✅ Yes — compare roots
Is B the parent of C?                   ❌ No — path compression may have erased this
What is the path from C to root?        ❌ No
How many hops between two nodes?        ❌ No

The parent pointers are just a mechanical trick to reach the root fast.
They carry no meaning beyond that.
If you need actual path or relationship information, Union-Find is the wrong
data structure — use a proper tree or graph instead.

Performance
Operation           NaiveW          ith both optimizations
Find(x)             O(n)                O(α(n)) ≈ O(1)
Union(x,y)          O(n)                O(α(n)) ≈ O(1)
α is the inverse Ackermann function — practically never exceeds 5 for any real input size.
Two optimizations that achieve this:
Path compression — on every Find, rewire all visited nodes directly to root
Union by rank — always attach shorter tree under taller tree to keep trees flat


Classic Use Cases
Problem                                 How Union-Find Helps
Network connectivity                    Are computers A and B in the same network?
Social groups                           Are two people in the same friend circle?
Cycle detection in undirected graphs    Before adding edge (u,v), if Find(u)==Find(v) → cycle
Number of connected components          Count how many distinct roots existK
ruskal's Minimum Spanning Tree          Greedily add edges, skip any that would form a cycle
Grid problems                           Are two cells in the same connected island?

The signal to reach for Union-Find: your problem involves elements that get
dynamically grouped together over time, and you need to query same group or not
very frequently.
 */
public class UnionFind {

    // parent[i] stores the parent of element i.
    // If parent[i] == i, then i is the root (representative/leader) of its set.
    // Example after some unions: parent = [0, 0, 0, 3, 3]
    //   means 0 is root of {0,1,2} and 3 is root of {3,4}
    private int[] parent;

    // rank[i] is an upper bound on the height of the tree rooted at i.
    // We use this to keep trees flat — always attach the shorter tree
    // under the taller one. Starts at 0 for every element.
    private int[] rank;

    // Constructor: initialize the structure for 'n' elements (0 to n-1).
    // At the start, every element is its own set — no unions have happened yet.
    public UnionFind(int n) {
        parent = new int[n];
        rank   = new int[n];

        // make_set for every element upfront
        for (int i = 0; i < n; i++) {
            InitializeSetForElement(i);
        }
    }

    // -------------------------------------------------------------------------
    // InitializeSetForElement(v)
    //
    // Creates a brand new set containing only the single element v.
    // v becomes its own parent (it is its own root/leader).
    // Rank starts at 0 — a single node has height 0.
    //
    // Example: InitializeSetForElement(3)
    //   parent[3] = 3   ← points to itself, meaning "I am my own root"
    //   rank[3]   = 0
    // -------------------------------------------------------------------------
    public void InitializeSetForElement(int v) {
        parent[v] = v;   // v is its own parent → v is the root of its own set
        rank[v]   = 0;   // height of a single-node tree is 0
    }

    // -------------------------------------------------------------------------
    // find_set(v)
    //
    // Returns the representative (root/leader) of the set that contains v.
    // Follows parent pointers upward until it reaches the root
    // (a node whose parent is itself).
    //
    // Uses PATH COMPRESSION:
    //   After finding the root, every node we visited along the way
    //   gets its parent set directly to the root.
    //   This flattens the tree so future find_set calls are nearly O(1).
    //
    // Example — before find_set(4):
    //   4 → 3 → 1 → 0 (root)
    //
    // Example — after find_set(4) with path compression:
    //   4 → 0
    //   3 → 0    ← all rewired directly to root
    //   1 → 0
    //
    // Note: We lose the fact that "3 was parent of 4" and "1 was parent of 3".
    // That's intentional — Union-Find never needs those intermediate relationships.
    // It only ever needs to know the root. The shortcuts make that faster.
    // -------------------------------------------------------------------------
    public int find_set(int v) {

        // Base case: v is the root — it is its own parent
        if (parent[v] == v) {
            return v;
        }

        // Recursive case:
        //   1. Recursively find the root of v's parent
        //   2. Assign that root directly as v's parent (path compression)
        //   3. Return the root
        parent[v] = find_set(parent[v]);  // path compression happens here

        return parent[v];
    }

    // -------------------------------------------------------------------------
    // union_sets(a, b)
    //
    // Merges the set containing 'a' with the set containing 'b'.
    // If they are already in the same set, does nothing.
    //
    // Uses UNION BY RANK to keep trees flat:
    //   Always attach the tree with LOWER rank under the tree with HIGHER rank.
    //   This way the taller tree's height never increases — the shorter tree
    //   just tucks underneath at an existing level.
    //
    //   Only bump the rank when BOTH roots have EQUAL rank.
    //   That is the only case where the merge genuinely makes the tree taller.
    //
    // Three cases:
    //
    //   Case 1 — rank[rootA] < rank[rootB]:
    //     Attach rootA under rootB. rootB stays root.
    //     rank[rootB] unchanged — tree didn't get taller.
    //
    //       rootB (rank 2)          rootB (rank 2)  ← unchanged
    //        / \           →         / | \
    //       x   y                   x  y  rootA
    //                                      |
    //                                    (rootA's subtree)
    //
    //   Case 2 — rank[rootA] > rank[rootB]:
    //     Mirror of Case 1. Attach rootB under rootA. rank[rootA] unchanged.
    //
    //   Case 3 — rank[rootA] == rank[rootB]:
    //     Attach rootB under rootA (arbitrary choice).
    //     Now rootA is one level taller than it was → bump rank[rootA] by 1.
    //
    //       rootA (rank 1)   rootB (rank 1)        rootA (rank 2)
    //        /          +      /          →          /    \
    //       x                 y                     x     rootB
    //                                                      /
    //                                                     y
    // -------------------------------------------------------------------------
    public void union_sets(int a, int b) {

        // Step 1: find the root/leader of each element's set
        int rootA = find_set(a);
        int rootB = find_set(b);

        // Step 2: if both have the same root, they are already in the same set
        // nothing to do
        if (rootA == rootB) {
            return;
        }

        // Step 3: merge by rank — attach smaller rank tree under larger rank tree
        if (rank[rootA] < rank[rootB]) {
            // rootB's tree is taller → attach rootA's tree under rootB
            // rootB becomes the root of the merged set
            // rank[rootB] stays the same — its height didn't change
            parent[rootA] = rootB;

        } else if (rank[rootA] > rank[rootB]) {
            // rootA's tree is taller → attach rootB's tree under rootA
            // rootA becomes the root of the merged set
            // rank[rootA] stays the same — its height didn't change
            parent[rootB] = rootA;

        } else {
            // rank[rootA] == rank[rootB] — both trees same height
            // Attach rootB under rootA (arbitrary choice, either works)
            // The merged tree is now one level taller than either was
            // → bump rank[rootA] by 1
            parent[rootB] = rootA;
            rank[rootA]++;          // only time rank ever increases
        }
    }

    // -------------------------------------------------------------------------
    // Helper: areConnected(a, b)
    //
    // Returns true if a and b are in the same set.
    // This is the most common query Union-Find is used for.
    // Simply checks if they share the same root/leader.
    // -------------------------------------------------------------------------
    public boolean areConnected(int a, int b) {
        return find_set(a) == find_set(b);
    }


    // -------------------------------------------------------------------------
    // Quick demo
    // -------------------------------------------------------------------------
    public static void main(String[] args) {

        // Create 6 elements: 0, 1, 2, 3, 4, 5
        // Initially each element is its own set: {0},{1},{2},{3},{4},{5}
        UnionFind uf = new UnionFind(6);

        uf.union_sets(0, 1);   // {0,1}, {2}, {3}, {4}, {5}
        uf.union_sets(1, 2);   // {0,1,2}, {3}, {4}, {5}
        uf.union_sets(3, 4);   // {0,1,2}, {3,4}, {5}

        // Are 0 and 2 connected? → YES (same group)
        System.out.println(uf.areConnected(0, 2)); // true

        // Are 0 and 3 connected? → NO (different groups)
        System.out.println(uf.areConnected(0, 3)); // false

        uf.union_sets(2, 3);   // {0,1,2,3,4}, {5}

        // Now 0 and 3 are connected
        System.out.println(uf.areConnected(0, 3)); // true
    }
}