## Model and Topic Connection

The problem models an undirected weighted multigraph $G = (V, E)$ with $|V| = N$ vertices (data centers) and $|E| = M$ edges (candidate links) of positive weight $w(e) > 0$. A minimum-cost connected backbone spanning all vertices corresponds to a **Minimum Spanning Tree (MST)** whenever $G$ is connected.

## Algorithm and Invariant

We use **Kruskal's algorithm** together with a **Disjoint Set Union (DSU)** structure using path compression and union by size/rank:

1. Sort all $M$ edges in non-decreasing order of weight $w_i$.
2. Iterate through the sorted edges. If $u_i$ and $v_i$ belong to different components, merge the components, add $w_i$ to the total cost, and decrement the component count by $1$. Self-loops and redundant parallel edges connecting already-connected components are naturally skipped.
3. **Invariant:** At every step, the chosen edges form a subset of some valid MST, and the DSU sets match the connected components of the selected edge set.

If more than $1$ connected component remains after scanning all edges, the graph is disconnected and no valid spanning backbone exists, so the answer is `-1`.

## Complexity and Data Types

* **Time complexity:** $O(M \log M + M \alpha(N))$, where $\alpha$ is the inverse Ackermann function. For $M \le 5 \cdot 10^5$, this runs well within $1.5$ s.
* **Space complexity:** $O(N + M)$ to store the edge list and DSU arrays.
* **Integer overflow:** The total cost can reach up to $(2 \cdot 10^5 - 1) \cdot 10^9 \approx 2 \cdot 10^{14}$, exceeding a 32-bit signed integer ($\approx 2.14 \cdot 10^9$). Use a 64-bit integer type (`long long` / `int64_t`).