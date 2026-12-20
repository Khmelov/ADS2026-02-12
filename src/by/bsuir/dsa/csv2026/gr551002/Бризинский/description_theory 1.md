## Core Model (Kruskal's Algorithm + DSU)

The problem reduces to finding a Minimum Spanning Tree (MST) over the connected components formed by the existing links:

1. **Condense existing topology:** using a Disjoint Set Union (DSU) structure, unite all $E$ existing links. Cycles, parallel edges, and self-loops ($u = v$) are ignored automatically. Suppose $C \ge 1$ connected components remain.
2. **SLA filtering:** keep only commercial offers satisfying $l_i \le L_{\max}$ and $u_i \ne v_i$.
3. **Greedy sweep (Kruskal):** sort valid offers in non-decreasing order of cost $w_i$. For each edge $(u_i, v_i, w_i)$, if `find(u_i) != find(v_i)`, merge the components, add $w_i$ to $W_{\min}$, and increment $K$. Stop early once the number of components reaches $1$.

## Invariant and Correctness

- **Cost optimality:** by the MST cut property, the minimum-weight edge connecting two distinct components of the current forest is safe and belongs to some minimum spanning tree of the condensed graph.
- **Uniqueness of $K$:** existing links fix exactly $C$ initial components, and every new offer has strictly positive cost $w_i \ge 1$. Thus, any minimum-cost set of new links connecting all $C$ components forms a spanning tree of size $K = C - 1$, regardless of tie-breaking among equal-weight edges.
- If more than one component remains after processing all valid offers, full connectivity is impossible and the answer is `-1`.

## Complexity

- **Time:** $O(M \log M + (E + M)\alpha(N))$, where $\alpha(N)$ is the inverse Ackermann function (using path compression and union by size).
- **Space:** $O(N + M)$ for DSU arrays and the filtered offer array.
- **Data types:** total cost can reach $(N - 1) \cdot 10^9 \approx 2 \cdot 10^{14} > 2^{31} - 1$, so 64-bit `long` must be used for $W_{\min}$ in Java.