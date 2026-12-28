# Brief Theory

## Topological Sorting

For a directed graph $G = (V, E)$, a **topological sort** is an ordering of vertices such that for every edge $(u, v) \in E$, vertex $u$ comes earlier in this ordering than vertex $v$.

Such an ordering exists if and only if the graph has no cycles, i.e., it is a **directed acyclic graph** (**DAG**).


## Idea of Kahn's Algorithm

For each vertex $v$, we maintain a counter $d_v$ reflecting the current number of edges incoming to it (the in-degree):

1. Place all vertices with $d_v = 0$ into a queue as available for processing.
2. While the queue is not empty, extract a vertex $u$ and add it to the topological order.
3. For each outgoing edge $(u, v)$, decrease $d_v$ by $1$ (virtually removing this edge from the graph). If after this $d_v = 0$, place $v$ into the queue.

In a finite acyclic graph, at each step there will be a vertex with $d_v = 0$, so all $|V|$ vertices will pass through the queue. If fewer than $|V|$ vertices are processed, then the graph is cyclic.


## Dynamic Programming on a DAG

The absence of cycles and the existence of a topological order allow computing functions on vertices (for example, the length of the shortest or longest path) in a single pass.

Let each vertex $v$ be given a weight $w_v$. Denote by $dp[v]$ the largest total weight of a path ending at vertex $v$. Initially, $dp[v] = w_v$ for all vertices $v$.

If we compute the value of $dp[v]$ along the edges in topological order, by the time vertex $u$ is processed all paths leading into $u$ have already been considered, which means the value of $dp[u]$ is final and will not change. When processing each outgoing edge $(u, v)$, we update the value for $v$:

$$dp[v] = \max\left(dp[v],\; dp[u] + w_v\right)$$

The final answer across the entire graph is $\max_{v \in V} dp[v]$.


## Complexity

* **Time:** $O(|V| + |E|)$ — each vertex enters the queue at most once, and each edge is examined once.
* **Space:** $O(|V| + |E|)$ — to store the graph, the counters $d_v$, $dp[v]$, and the queue.