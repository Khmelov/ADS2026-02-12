# Priority-Based Topological Sorting

## Model and Data Structures

Chunk dependencies form a directed graph $G = (V, E)$ with $|V| = N$ and $|E| = M$, where an edge $u \to v$ requires loading $u$ before $v$. We maintain:
- adjacency lists `adj[1..N]` for outgoing edges $u \to v$;
- an in-degree array `inDegree[1..N]` tracking remaining prerequisites for each chunk $v$;
- a binary min-heap `pq` storing pairs $(p_u, u)$ for ready chunks, ordered by ascending $p_u$ and then ascending $u$.

## Kahn's Algorithm and Invariant

1. For each edge $u \to v$, append $v$ to `adj[u]` and increment `inDegree[v]`.
2. Push all vertices $i \in [1, N]$ with `inDegree[i] == 0` into `pq`.
3. While `pq` is non-empty: extract $u$ with the minimum key $(p_u, u)$, append $u$ to the loading order, and decrement `inDegree[v]` for each $v \in \text{adj}[u]$ (pushing $(p_v, v)$ into `pq` once `inDegree[v] == 0`).
4. If $N$ vertices were loaded, output `OK` and the schedule; otherwise, a cycle (or self-loop $u \to u$) exists, and the blocked vertices are those with `inDegree[i] > 0`.

> **Invariant:** At every step, `pq` contains exclusively the unloaded vertices with `inDegree[v] == 0`. Greedily extracting the minimum yields the unique priority-optimal schedule.

## Complexity Analysis

- **Time:** $O((N + M) \log N)$ — each vertex enters and leaves the heap at most once in $O(\log N)$, and each edge is traversed once.
- **Space:** $O(N + M)$.
- **Integer Overflow:** With $N \le 2 \cdot 10^5$ and $p_i \le 10^9$, the blocked priority sum can reach $2 \cdot 10^{14} > 2^{31} - 1$, requiring a 64-bit `long` type.