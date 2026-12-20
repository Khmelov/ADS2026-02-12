Imagine planning a drive using a navigation app when you have $K$ free toll-lane vouchers in your pocket (or, in network engineering terms, a QoS quota of $K$ priority hops). A standard navigator only looks at baseline travel times and picks the fastest normal route. Yet if an alternative road has a single congested bottleneck that a voucher clears almost instantly, taking that seemingly slower road can yield a much faster trip overall.

Classical Dijkstra's algorithm maintains only one number per node $v$ — the best known distance $d[v]$. Here, that is not enough: arriving at server $v$ earlier might mean we already burned our entire quota, whereas another path reaches $v$ slightly later with QoS upgrades still in reserve — and wins on the rest of the route.

### State-Space (Layered) Graph

To restore Dijkstra's ability to make locally optimal choices, we include the consumed quota in the state itself.

**Definition.** A *state* is a pair $(v, k)$, where $v \in \{1, \dots, N\}$ is the current network node, and $k \in \{0, \dots, K\}$ is the number of priority QoS hops used so far on the path from gateway $1$ to $v$.

Conceptually, this expands the network into $K + 1$ stacked layers with $V' = N(K + 1)$ states in total:

- Layer $k = 0$ represents routes that have used zero priority hops.
- Layer $k = 1$ represents routes that have used one priority hop, and so on up to layer $k = K$.

For each bidirectional link $(u, v)$ with standard delay $t$ and priority delay $f$, state $(u, k)$ has two types of transitions:

$$
\begin{aligned}
(u, k) &\xrightarrow{\;t\;} (v, k) && \text{(standard hop within layer } k\text{)} \\
(u, k) &\xrightarrow{\;f\;} (v, k + 1) && \text{(priority QoS hop to layer } k + 1\text{, if } k < K\text{)}
\end{aligned}
$$

Symmetric transitions apply from $(v, k)$ to $u$. Notice that we do not need to physically duplicate the adjacency list $K + 1$ times in memory: we store the original graph once and generate both transitions on the fly while scanning neighbors:

```java
// 1. Standard mode (stay in layer 'used')
long nextNormal = dist + edge.normalDelay;
if (nextNormal < d[v][used]) {
    d[v][used] = nextNormal;
    pq.add(new State(nextNormal, v, used));
}

// 2. Priority QoS mode (advance to layer 'used + 1')
if (used < k && edge.fastDelay < edge.normalDelay) {
    long nextFast = dist + edge.fastDelay;
    if (nextFast < d[v][used + 1]) {
        d[v][used + 1] = nextFast;
        pq.add(new State(nextFast, v, used + 1));
    }
}
```

Checking `edge.fastDelay < edge.normalDelay` is a clean pruning step: spending a quota unit on a link where QoS gives no improvement ($f_i = t_i$) is never beneficial.

### Invariant and Early Termination

Even though the underlying network is undirected (and thus contains cycles), every transition in the expanded state graph has a strictly positive weight ($1 \le f_i \le t_i$). Moreover, cross-layer edges only move forward ($k \to k + 1$), so there are no negative or zero-weight cycles.

**Dijkstra's Invariant.** When a state $(u, k)$ is popped from the min-priority queue for the first time, its distance $d[u][k]$ is final and equals the minimum possible latency of any route from $(1, 0)$ to $(u, k)$.

Two practical consequences follow immediately:
1. Bouncing back and forth across a link is always suboptimal because latency strictly increases.
2. We do not need to wait until all $K + 1$ layers of target node $N$ are settled. The very first popped state of the form $(N, k^*)$ gives the global optimum:
   $$\text{ans} = \min_{0 \le k \le K} d[N][k].$$

If the priority queue becomes empty without reaching node $N$ in any layer, node $N$ lies in a different connected component and the answer is `-1`.

### Complexity and Practical Notes

Given $N$ nodes, $M$ links, and quota $K$:
- **States:** $V' = N(K + 1)$.
- **Transitions:** $E' \le 2M(2K + 1)$ (standard and priority transitions for each direction).
- **Time complexity:** $O\big((N + M) K \log(NK)\big)$. For $N \le 5 \cdot 10^4$, $M \le 10^5$, and $K \le 10$, this takes a few million operations and runs in a fraction of a second.
- **Space complexity:** $O(NK + M)$. A 64-bit distance array (`long` / `int64`) of size $N(K + 1)$ takes roughly $4.4\text{ MB}$.

One subtle bug to watch out for is **32-bit integer overflow**: across a path of even a few dozen hops with latencies up to $10^9$, total latency easily exceeds $2^{31} - 1 \approx 2.14 \cdot 10^9$, so all distance calculations must use 64-bit integers (`long` / `int64`).
