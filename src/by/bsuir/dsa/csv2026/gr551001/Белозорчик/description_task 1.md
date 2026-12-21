# Routing with Tunnel Quota

### Background

You are developing a routing controller module in an overlay network (similar to SR-MPLS; knowledge of the protocol is not required). Packets traverse regular channels hop by hop, and enter strict-segment tunnels only if the segment is explicitly listed in the route. Line-card hardware limits the length of this segment list (label-stack depth, MSD — Maximum SID Depth). For a flow you must find a route with minimum total latency subject to this constraint.

### Problem Statement

Given a network of $N$ routers and $M$ bidirectional channels. Channel $i$ ($1 \le i \le M$) connects nodes $u_i$ and $v_i$ and has type $\mathrm{type}_i \in \{0, 1\}$ and latency $t_i$ milliseconds; latency and label cost are the same in both directions:

- type $0$ (regular channel): traversal takes $t_i$ ms and spends $0$ labels;
- type $1$ (strict-segment tunnel): traversal takes $t_i$ ms and spends exactly $1$ label — it cannot be traversed for free.

Latency $t_i$ is given per channel and is not tied to its type: a tunnel can be either faster or slower than a regular channel. Parallel channels between the same pair of nodes with different types and latencies are allowed — they are separate and are not merged. Self-loops ($u_i = v_i$) are absent.
Given a source $S$, a destination $T$ and a quota $K$. A route is a sequence of $r \ge 0$ traversals of specific channels leading from $S$ to $T$ (each channel may be traversed in either direction). Its latency equals the sum of latencies of traversed channels, and the number of spent labels equals the number of traversals over type $1$ channels (when $K = 0$ they are unavailable). You must spend **at most $K$** labels: from $0$ to $K$ is allowed, you do not have to spend exactly $K$.
Find the minimum total latency of a valid route from $S$ to $T$, or print `-1` if no such route exists (`-1` is possible even when the network is physically connected). If $S = T$, the answer is $0$ (an empty route of $r = 0$ channels is valid).
Assume latencies are constant and add up linearly; there are no latencies inside routers themselves, network load or packet loss. Brute-forcing all routes or tunnel subsets takes exponential time, and one best latency `dist[u]` per node gives a wrong answer: a faster path may have spent labels needed further along (see the example).

### Input Format

The first line contains five integers $N$, $M$, $K$, $S$ and $T$ separated by spaces. The next $M$ lines contain four integers $u_i$, $v_i$, $t_i$ and $\mathrm{type}_i$ each — endpoints of the $i$-th channel, its latency in milliseconds and its type ($0$ or $1$). Nodes are numbered from $1$ to $N$.

### Output Format

Print one integer — the minimum total latency in milliseconds along a valid route from $S$ to $T$, or `-1` if no such route exists.

### Constraints

- $1 \le N \le 2\,500$;
- $0 \le M \le 3\,000$ ($M = 0$, isolated nodes and disconnected networks are allowed);
- $0 \le K \le 50$ ($K$ may exceed $N$ and the total number of tunnel channels);
- $1 \le S, T \le N$, $S = T$ is allowed;
- $1 \le u_i, v_i \le N$, $u_i \ne v_i$ for all $i$;
- $1 \le t_i \le 10^{9}$, $\mathrm{type}_i \in \{0, 1\}$ for all $i$.

Total route latency can exceed $2^{31} - 1$ (for a route without repeated nodes it is at most $(N - 1) \cdot 10^{9} \le 2.499 \cdot 10^{12}$, and a cycle only adds latency and labels), so compute sums in a 64-bit type (`long` in Java, `long long` in C++); node numbers and indices fit into `int`.

### Example

**Input**
```text
4 6 1 1 4
1 2 30 0
1 2 3 1
1 3 5 0
3 2 5 0
2 4 40 0
2 4 4 1
```

**Output**
```text
14
```

**Explanation.** Tunnels $1 \to 2$ ($3$ ms) and $2 \to 4$ ($4$ ms) would give a $3 + 4 = 7$ ms route, but require $2$ labels when $K = 1$. If you go from $1$ to node $2$ through the $3$ ms tunnel, the single label is spent, and only the $40$ ms regular channel remains on to node $4$ — $43$ ms in total. The optimal route takes regular channels $1 \to 3 \to 2$ for $5 + 5 = 10$ ms spending no labels, and spends its single allowed label on tunnel $2 \to 4$ for $4$ ms: $5 + 5 + 4 = 14$ ms in total.