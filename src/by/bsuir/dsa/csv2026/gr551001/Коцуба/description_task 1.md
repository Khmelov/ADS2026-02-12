# QoS Quota Routing

## Context and Problem Statement

In a distributed infrastructure of $N$ servers (routers) connected by $M$ bidirectional network links, a critical request must be delivered from the ingress gateway (node $1$) to the target storage service (node $N$) with minimum total latency.

Each link $i$ can operate in two modes:
- **Standard mode (shared pool):** the baseline latency is $t_i$ microseconds.
- **Priority mode (QoS / dedicated lane):** the latency drops to $f_i$ microseconds ($1 \le f_i \le t_i$).

To avoid exhausting priority queues on network hardware, the SLA policy allows enabling priority QoS on **at most $K$ hops** along the chosen route. Using the full quota $K$ is not required.

As the network grows to $5 \cdot 10^4$ nodes, brute-force route enumeration degrades exponentially in time, while computing a standard shortest path first and then upgrading the $K$ most profitable edges produces wrong answers: sometimes it is optimal to take a route with higher baseline latency in order to gain a larger QoS speedup.

Determine the minimum total latency to deliver the request from node $1$ to node $N$ without exceeding the quota $K$, or report that the target node is unreachable.

## Formal Model and Assumptions

Within this model, we assume that:
1. The network is represented as an undirected weighted multigraph: parallel links with different latencies may exist between the same pair of nodes, and self-loops ($u_i = v_i$) are allowed.
2. At each step along a chosen link $i$, the packet either traverses it in standard mode with latency $t_i$ (spending $0$ quota) or in priority mode with latency $f_i$ (spending $1$ unit of the available quota $K$).
3. Processing overhead inside nodes is negligible; the total latency is the sum of latencies of all traversed hops.
4. Node $1$ and node $N$ are always distinct ($N \ge 2$).

## Input Format

The first line contains three integers $N, M, K$:
$$2 \le N \le 5 \cdot 10^4, \quad 1 \le M \le 10^5, \quad 0 \le K \le 10.$$

Each of the next $M$ lines describes one bidirectional link and contains four integers $u_i, v_i, t_i, f_i$:
$$1 \le u_i, v_i \le N, \quad 1 \le f_i \le t_i \le 10^9.$$

## Output Format

Print a single integer — the minimum total latency (in microseconds) along a path from node $1$ to node $N$ using at most $K$ priority hops. If node $N$ is unreachable from node $1$, print `-1`.

> **Note:** the total latency may exceed the range of a 32-bit signed integer (`int`), so you must use a 64-bit integer type (`long` / `int64`) for calculations and output.

## Examples

### Example 1

**Input:**
```text
4 4 1
1 2 10 10
2 4 10 10
1 3 15 1
3 4 12 12
```

**Output:**
```text
13
```

**Explanation for Example 1:**  
The standard shortest path without quota is `1 → 2 → 4` with latency $10 + 10 = 20$ (QoS provides no reduction on these links). With quota $K = 1$, however, it is optimal to take the route `1 → 3 → 4` and enable priority mode on link `(1, 3)`, yielding a total latency of $1 + 12 = 13$.

### Example 2

**Input:**
```text
4 2 2
1 2 5 2
3 4 8 3
```

**Output:**
```text
-1
```

**Explanation for Example 2:**  
Nodes $1$ and $4$ lie in different connected components, so no valid route exists.
