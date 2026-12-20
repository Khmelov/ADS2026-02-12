# Bridges in a Graph: Short Theory

**Model.** Devices are vertices and cables are edges of an undirected graph. Only a **bridge** causes damage: an edge whose removal puts its endpoints into different connected components.

**Why not brute force.** Removing each edge and traversing the graph again costs $O(M \cdot (N + M))$, about $10^{11}$ operations under our constraints.

**DFS tree.** Run a depth-first search. The edges used to reach new vertices form a tree. Every other edge goes from a vertex to its ancestor. Such an edge lies on a cycle, so it is not a bridge. Hence only tree edges can be bridges.

For every vertex $v$ compute:

- $tin[v]$: the time the search entered $v$;
- $low[v]$: the smallest $tin$ reachable from the subtree of $v$ by going down tree edges and then using at most one back edge.

**Criterion.** A tree edge $(p, v)$, where $p$ is the parent of $v$, is a bridge if and only if

$$low[v] > tin[p].$$

In this case the subtree of $v$ has no other way to reach $p$ or anything above it.

**Damage.** Let $s[v]$ be the size of the subtree of $v$ and $C$ the size of its connected component. Removing the bridge separates exactly that subtree, so the number of lost pairs is

$$s[v] \cdot (C - s[v]).$$

Everything is computed in a single traversal.

**Two pitfalls.**

1. Parallel edges. Skip not the parent *vertex* but the exact *edge* you came by (use its index). A second cable to the parent then acts as a back edge.
2. Depth. A chain of $2 \cdot 10^5$ vertices may overflow the call stack, so a DFS with an explicit stack is safer.

**Complexity:** $O(N + M)$ time and memory.

**Further reading:** [cp-algorithms: Finding bridges](https://cp-algorithms.com/graph/bridge-searching.html)