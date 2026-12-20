# Brief Theory

## Topological Sorting

For a directed graph $G = (V, E)$, a **topological sort** is an ordering of its vertices such that for every edge $(u, v) \in E$, vertex $u$ comes before vertex $v$ in the ordering.

Such an ordering exists if and only if the graph has no cycles, meaning it is a **directed acyclic graph (DAG)**.


## Idea of Kahn's Algorithm

For each vertex $v$, we maintain a counter $d_v$ — the current number of incoming edges (its in-degree):

1. Vertices with $d_v = 0$ have no incoming edges — push them into a queue as ready to be processed.
2. While the queue is not empty, pop a vertex $u$ and append it to the topological order.
3. For each outgoing edge $(u, v)$, decrement $d_v$ by $1$ (virtually removing this edge from the graph). If $d_v = 0$ afterward, push $v$ into the queue.

In a finite acyclic graph, there is always a vertex with $d_v = 0$ at every step, so all $|V|$ vertices will pass through the queue. If fewer than $|V|$ vertices are processed, the graph contains a cycle.


## Dynamic Programming on a DAG

The absence of cycles and the existence of a topological order allow computing functions on vertices (such as the shortest or longest path length) in a single pass.

If $dp[v]$ is computed along the edges in topological order, then by the time vertex $u$ is processed, all paths leading to $u$ have already been considered, so the value of $dp[u]$ is final and will not change.


## Complexity

* **Time:** $O(|V| + |E|)$ — each vertex enters the queue at most once, and each edge is inspected once.
* **Space:** $O(|V| + |E|)$ — to store the graph, counters $d_v$, $dp[v]$, and the queue.