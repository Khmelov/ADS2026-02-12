### Core Model and Why Naive Approaches Fail

Running standard Dijkstra's algorithm with a single distance value $\text{dist}[u]$ per node fails because **Bellman's principle of optimality** does not hold for node indices alone. As seen in Example 1, reaching an intermediate node $u$ with a smaller latency over transport type `0` can yield a worse total path than reaching $u$ with a slightly larger latency over type `1` if the outgoing link uses type `1` and the switching penalty $P$ is large.

Building an explicit edge-to-edge line graph resolves history dependence, but on hub-and-spoke topologies (a central router of degree $\Theta(M)$) it generates $\Theta(M^2)$ transitions, causing memory and time blowups for $M = 2 \cdot 10^5$.

### State-Space Graph Reduction

A packet's state at any intermediate node is uniquely captured by the pair $(u, t)$, where:
* $u \in \{1, \dots, N\}$ is the current node;
* $t \in \{0, 1\}$ is the transport type of the incoming link used to reach $u$.

This splits the original graph into a state-space graph with **$2N$ vertices**:
1. **Initialization:** For every outgoing link $(S, v, w, t)$ from $S$, set $\text{dist}[v][t] = \min(\text{dist}[v][t], w)$ and push $(w, v, t)$ into a min-priority queue without applying penalty $P$.
2. **Transition Relaxation:** Upon popping a minimum-latency state $(d, u, t_{\text{prev}})$ with $d = \text{dist}[u][t_{\text{prev}}]$, iterate over all outgoing links $(u, v, w, t_{\text{next}})$ and compute:
   $$d_{\text{new}} = d + w + \begin{cases} 0, & \text{if } t_{\text{next}} = t_{\text{prev}}, \\ P, & \text{if } t_{\text{next}} \ne t_{\text{prev}}. \end{cases}$$
   If $d_{\text{new}} < \text{dist}[v][t_{\text{next}}]$, update the distance and push $(d_{\text{new}}, v, t_{\text{next}})$ onto the heap.
3. **Result:** $\min(\text{dist}[T][0], \text{dist}[T][1])$.

### Correctness and Complexity

* **Correctness:** Since $w_i \ge 1$ and $P \ge 0$, every transition in the state-space graph has a strictly positive weight. This preserves Dijkstra's invariant: the first time a state $(u, t)$ is popped from the priority queue, $\text{dist}[u][t]$ is guaranteed to be optimal.
* **Integer Overflow:** A simple path can accumulate up to $(N - 1) \cdot (10^9 + 10^9) \approx 2 \cdot 10^{14}$ microseconds, exceeding the 32-bit signed integer limit ($2^{31} - 1$). Distances must be stored in 64-bit integers (`long long` in C++, `long` in Java).
* **Time Complexity:** $O((N + M) \log N)$, as the state graph has at most $2N$ states and $2M$ directed transitions.
* **Space Complexity:** $O(N + M)$ for adjacency lists, the $N \times 2$ distance table, and the priority queue.