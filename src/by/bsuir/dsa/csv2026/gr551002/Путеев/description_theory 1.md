# Brief Theory

The system is modeled as a weighted directed graph $G = (V, E)$ with $V = \{1, \ldots, N\}$ and edge weights $w \ge 1$.

## Forward Phase (Rollout and Apply)

Let $\text{ready}[v]$ be the earliest time node $v$ finishes applying the configuration, with $\text{ready}[S] = 0$. From node $u$ ready at $\text{ready}[u]$, forwarding along edge $(u, v)$ of weight $w$ reaches $v \ne S$ at $\text{ready}[u] + w$, so $v$ finishes applying at $\text{ready}[u] + w + p_v$. Since $w \ge 1$ and $p_v \ge 0$, the effective transition weight

$$w'(u, v) = w + p_v$$

is non-negative. Thus, Dijkstra's algorithm from $S$ correctly computes $\text{ready}[v]$ for all $v \in V$ (the greedy invariant holds: popping $v$ from the min-heap finalizes its minimum ready time).

## Backward Phase (ACK Delivery)

Each node $v \ne S$ emits its ACK at time $\text{ready}[v]$ and routes it to $S$ along the shortest path in $G$ using the original edge weights $w$. Single-destination shortest paths to $S$ in $G$ are identical to single-source shortest paths from $S$ in the transposed graph $G^T$ (obtained by reversing every edge $(u, v, w)$ to $(v, u, w)$). A second Dijkstra run from $S$ on $G^T$ computes $\text{ack}[v]$ for all $v$.

## Result and Complexity

For $N = 1$, the answer is $0$. If either $\text{ready}[v] = +\infty$ or $\text{ack}[v] = +\infty$ for any $v \ne S$, return `-1`. Otherwise:

$$T = \max_{v \ne S} \bigl(\text{ready}[v] + \text{ack}[v]\bigr).$$

- **Time complexity:** $O((N + M) \log N)$ from two binary-heap Dijkstra runs.
- **Space complexity:** $O(N + M)$ for adjacency lists of $G$ and $G^T$, distance arrays, and the priority queue.
- **Integer width:** the answer can reach $\approx 3 \cdot 10^{14}$, requiring 64-bit integers (`long` in Java / `int64` / `long long`).
