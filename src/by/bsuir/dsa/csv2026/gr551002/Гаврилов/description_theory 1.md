## Core Model and Invariant

A route state is uniquely represented by a pair $(v, u)$, where $v \in \{1, \dots, N\}$ is the current router and $u \in \{0, 1\}$ indicates whether emergency mode has been used ($0$ means unused, $1$ means already used).

From state $(v, u)$ along a directed link $(v \to \mathit{to}, w, \mathit{is\_emergency\_only})$, the following transitions are possible:

1. If $\mathit{is\_emergency\_only} = 0$, the link is available in standard mode:
    - transition to $(\mathit{to}, u)$ with cost $w$.

2. If $\mathit{is\_emergency\_only} = 1$, the link is available only in emergency mode:
    - if $u = 0$, transition to $(\mathit{to}, 1)$ with cost $w + K$ is allowed;
    - if $u = 1$, the transition is forbidden because emergency mode has already been used.

The initial state is $(S, 0)$ with $dist[S][0] = 0$. All other distances are initially set to infinity.

Since $w \ge 0$ and $K \ge 0$, all edge weights in the expanded graph are non-negative. Therefore, Dijkstra's algorithm can be used to find the shortest paths.

**Dijkstra invariant:** when a state $(v, u)$ is extracted from the priority queue with the minimum current distance, its value $dist[v][u]$ is the minimum possible latency to reach router $v$ with the corresponding emergency-mode usage state.

Every valid route in the original graph corresponds to a path of equal total cost in the expanded graph. Conversely, every path in the expanded graph represents a valid route in the original graph, because a transition to state $u = 1$ can occur at most once.

After the algorithm finishes, the answer is:

$$ans = \min(dist[T][0], dist[T][1])$$

If both values are infinite, no valid route exists, and the output must be $-1$.

## Complexity

* **Time:** $O((N + M)\log N)$ — the expanded graph has exactly $2N$ states and at most $2M$ directed transitions (one per layer for standard links, and one transition from layer $0$ to layer $1$ for emergency-only links). A binary heap provides this complexity.
* **Space:** $O(N + M)$ — for the expanded graph's adjacency list and a distance array of size $2 \times N$ using 64-bit integers (`int64_t`).
