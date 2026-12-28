## Shortest Paths in an Unweighted Graph (BFS)

### Mathematical Model

Model the network as an undirected unweighted graph $G = (V, E)$, where $V = \{1, \dots, N\}$ are servers, $E$ are links ($|E| = M$), and $F \subseteq V$ are offline nodes ($|F| = K$). Routing occurs in the induced subgraph $G' = G[V \setminus F]$, where the shortest distance $d(S, v)$ is the minimum edge count from $S$ to $v$:

$$
d(S, v) = \begin{cases}
\min\{|P| \mid P \text{ is a path } S \leadsto v \text{ in } G'\}, & S, v \notin F \text{ and path exists}, \\
-1, & \text{otherwise}.
\end{cases}
$$

For $N \le 10^5$, the graph is stored as **adjacency lists** (`List<List<Integer>>`) using $O(N + M)$ memory.

### BFS Algorithm

**Breadth-First Search** (BFS) explores $G'$ layer by layer ($L_0, L_1, L_2, \dots$) from $S$ using a **FIFO** queue:

1. Initialize $\text{dist}[1..N] = -1$. If $S \in F$, return $\text{dist}$ immediately.
2. Set $\text{dist}[S] = 0$ and push $S$ into the queue.
3. While the queue is non-empty, pop $u$ and for each neighbor $v \in \text{adj}[u]$: if $v \notin F$ and $\text{dist}[v] = -1$, set $\text{dist}[v] = \text{dist}[u] + 1$ and push $v$.

> Assign $\text{dist}[v]$ **when enqueuing** so each vertex enters the queue at most once.

### Correctness & Multiple Queries

Queue invariant: vertices stay in non-decreasing distance order (at most two consecutive layers $k$ and $k+1$). Hence the first discovery of $v$ yields the exact shortest distance $d(S, v)$. The guard `!offline[v] && dist[v] == -1` automatically handles offline nodes, self-loops, and parallel edges.

A single BFS from $S$ precomputes $\text{dist}[v]$ for all vertices, answering each of the $Q$ queries in $O(1)$ instead of $O(Q(N + M))$.

### Pseudocode

```text
dist[1..N] <- -1
if offline[S]: return dist
dist[S] <- 0; queue.push(S)
while not queue.empty():
    u <- queue.pop()
    for v in adj[u]:
        if not offline[v] and dist[v] == -1:
            dist[v] <- dist[u] + 1
            queue.push(v)
```

### Complexity

- **Time:** $O(N + M + Q)$ — each vertex is enqueued $\le 1$ time, each edge is inspected $\le 2$ times, and each query takes $O(1)$.
- **Space:** $O(N + M)$ — adjacency lists, `dist` and `offline` arrays, and the BFS queue.