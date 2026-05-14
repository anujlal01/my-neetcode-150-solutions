package org.example.graphs;
/*
You start with a tree of n nodes.
Someone added one extra edge — creating exactly one cycle.
Your job is to find and remove that one extra edge to restore it back to a tree.
If multiple edges could be removed, return the one that appears last in the input array.
A valid tree has exactly two properties:
n nodes and n-1 edges
No cycles
Since we have n nodes and n edges (one extra),
there is exactly one cycle somewhere. We need to find the edge that created it.
 */
public class RedundantEdgeCausingCycle {

    /*
    The cleanest approach is to iterate through every node. If a node hasn't been visited yet, i
    t must be the start of a new component —
    so you do a DFS/BFS from it, marking everything you can reach. Then keep going
    through the node list.

    Step-by-step with Example 1
n=5, edges [[0,1],[1,2],[3,4]]

Node 0 not visited → count = 1, DFS from 0 → visits 1 → visits 2
Node 1 already visited → skip
Node 2 already visited → skip
Node 3 not visited → count = 2, DFS from 3 → visits 4
Node 4 already visited → skip
Return 2 ✓

count is not how many nodes are connected in a graph but how many "island" of graph exists or
how many separate graph exists.

     */


}
