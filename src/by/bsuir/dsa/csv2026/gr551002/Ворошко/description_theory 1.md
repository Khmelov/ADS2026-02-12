## Key Model: Bipartite Graph

Instead of constructing a quadratic service-to-service graph, we model the system as a **directed bipartite graph** $G = (V_{\text{srv}} \cup V_{\text{top}}, E)$:
- Vertices $1, \dots, N$ represent microservices ($V_{\text{srv}}$).
- Vertices $N + 1, \dots, N + K$ represent topics ($V_{\text{top}}$), where topic $t$ is mapped to vertex $N + t$.
- Each write link $(u, t)$ adds a directed edge $u \to (N + t)$.
- Each read link $(v, t)$ adds a directed edge $(N + t) \to v$.

One propagation step from service $u$ to service $v$ via topic $t$ corresponds directly to a path of length $2$ in $G$:
$$u \to (N + t) \to v.$$

## Invariant and Correctness

We run Breadth-First Search (**BFS**) starting from $S$ on $G$, maintaining a distance array $\text{dist}[1 \dots N + K]$ initialized to $-1$, with $\text{dist}[S] = 0$.

1. **BFS Layer Parity Invariant:**
   Since edges in $G$ only connect vertices from opposite parts of the bipartition, for every reachable vertex $x$:
    - if $x \in V_{\text{srv}}$, $\text{dist}[x] = 2d$ (even), where $d$ is the minimum number of service propagation steps from $S$ to $x$;
    - if $x \in V_{\text{top}}$, $\text{dist}[x] = 2d + 1$ (odd).
2. **Optimality and Avoiding the $O(N^2)$ Bottleneck:**
   Both services **and topics** must be marked visited ($\text{dist}[x] \neq -1$). Failing to mark a topic as visited upon first reaching it causes its subscriber list to be scanned repeatedly for every publisher, degrading complexity back to $O(N^2)$ on high-fanout topics. Marking topics ensures each topic's outgoing edges are traversed at most once.
3. **Counting Affected Services:**
   Every reachable vertex $x \le N$ is enqueued at most once, so incrementing the counter whenever a service vertex is discovered yields the exact number of affected services (including $S$). The minimum steps to $T$ is $\text{dist}[T] / 2$ if $\text{dist}[T] \neq -1$, or $-1$ otherwise.

## Complexity Analysis

Let $V = N + K$ and $E = W + R$.
- **Time Complexity:** $O(N + K + W + R)$ — building the adjacency lists and running BFS, touching every vertex and every edge at most once. All indices and counts fit comfortably in 32-bit signed integers (`int`, since $N + K \le 4 \cdot 10^5$).
- **Space Complexity:** $O(N + K + W + R)$ for the adjacency structure, the $\text{dist}$ array, and the BFS queue.