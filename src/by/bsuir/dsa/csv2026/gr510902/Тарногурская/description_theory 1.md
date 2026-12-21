### DSU Limitations and Reversing Time

A Disjoint Set Union (DSU) structure supports two operations: `find(v)` (locating the representative of a component) and `union(u, v)` (merging two components). With path compression and union by size, the amortized cost per operation is $O(\alpha(N))$, where $\alpha(N)$ is the inverse Ackermann function ($\alpha(N) \le 4$ for all practical values $N \le 10^{80}$).

The problem is that a standard DSU cannot efficiently delete edges or split components back apart. Recomputing connected components with BFS or DFS after each of the $Q$ failures takes $O(Q(N + M))$ time, which times out when $N, M, Q \sim 2 \cdot 10^5$.

Since the entire sequence of failures $e_1, \dots, e_Q$ is given upfront (an offline problem), we can reverse the timeline:

1. Mark all $Q$ failed links and build the final graph $G_Q$ by inserting only the surviving links into the DSU.
2. The current metric $C(G_Q)$ is the answer after the last failure: $\text{ans}[Q] = C(G_Q)$.
3. Iterate backwards through the log for $k = Q, Q - 1, \dots, 2$: restore link $e_k$ using `union` and store the updated metric in $\text{ans}[k - 1]$.

This reduces all edge deletions to standard merge operations.

### Maintaining the Metric and Invariant

For each component $A$, we store the total weight of its servers at its root:

$$W(A) = \sum_{v \in A} w_v$$

Initially, with no links added, each vertex forms a singleton component with weight $W(\{v\}) = w_v$, and the connectivity metric is $C = 0$.

Invariant: after every operation, `connectedPairs` holds the exact sum $\sum w_u w_v$ over all unordered pairs of distinct vertices $(u, v)$ currently in the same DSU component.

When adding an edge $(u, v)$, there are two cases:

- $\text{find}(u) = \text{find}(v)$: the servers are already connected (for instance, via a parallel link or a cycle), so components remain unchanged and $\Delta C = 0$.
- $\text{find}(u) \neq \text{find}(v)$: two disjoint components $A$ and $B$ merge.

The contribution of a single component $X$ to the total sum is:

$$C(X) = \frac{1}{2}\left(W(X)^2 - \sum_{x \in X} w_x^2\right)$$

When $A$ and $B$ merge into $A \cup B$ with total weight $W(A \cup B) = W(A) + W(B)$, the change in the metric is:

$$\begin{aligned} \Delta C &= C(A \cup B) - C(A) - C(B) \\ &= \frac{(W(A) + W(B))^2 - W(A)^2 - W(B)^2}{2} \\ &= W(A) \cdot W(B) \end{aligned}$$

Intuitively, every service instance in $A$ becomes newly reachable from every service instance in $B$. Transit nodes with $w_i = 0$ require no special handling: attaching them yields $\Delta C = 0$ while still linking other servers inside the DSU.

```java
void union(int u, int v) {
    int ru = find(u), rv = find(v);
    if (ru == rv) return;
    if (size[ru] < size[rv]) {
        int tmp = ru;
        ru = rv;
        rv = tmp;
    }
    connectedPairs += weight[ru] * weight[rv];
    parent[rv] = ru;
    size[ru] += size[rv];
    weight[ru] += weight[rv];
}
```

### Complexity and Integer Bounds

- Time complexity: $O(N + (M + Q)\,\alpha(N))$ — initializing $N$ singletons and performing at most $M$ `union` calls (each link is inserted at most once).
- Space complexity: $O(N + M + Q)$ for the DSU arrays, edge list, and offline answers.
- Integer bounds: the total cluster weight is $S = \sum w_i \le 2 \cdot 10^5 \cdot 10^4 = 2 \cdot 10^9$, so the maximum metric does not exceed $\frac{1}{2} S^2 = 2 \cdot 10^{18}$. This overflows a 32-bit signed `int` ($2^{31} - 1 \approx 2.14 \cdot 10^9$), but fits comfortably in a 64-bit signed `long` ($\approx 9.22 \cdot 10^{18}$).