# Cluster Quorum Monitoring Under Cascading Link Failures

## Problem Context

A distributed database using quorum-based replication operates on a cluster of $N$ servers connected by $M$ bidirectional network links (fiber-optic cables). Each server $i$ has a compute capacity (voting weight) $w_i$. To prevent data divergence (*split-brain*), only a connected cluster partition whose total server weight is at least a given quorum threshold $K$ is allowed to serve write traffic.

During a cascading network incident, the monitoring system recorded a chronological log of $Q$ link failure events. For post-mortem analysis, engineers must reconstruct the exact timeline of cluster degradation: determine the maximum total weight of any connected partition after each failure event, and identify when quorum is lost.

When the number of servers, links, and events scales up to $2 \cdot 10^5$, a naive approach—recomputing connected components via DFS or BFS after every failure—takes $O(Q \cdot (N + M))$ time and leads to timeouts. You must design an algorithm that solves the problem in near-linear time.

## Formal Statement and Assumptions

You are given an undirected multigraph with $N$ vertices (numbered $1$ through $N$) and $M$ edges (numbered $1$ through $M$).

* Each vertex $i$ ($1 \le i \le N$) has a positive integer weight $w_i$.
* Each edge $e$ ($1 \le e \le M$) connects two distinct vertices $u_e$ and $v_e$ ($u_e \ne v_e$). Multiple redundant links between the same pair of servers (parallel edges) are allowed; they are independent and identified by their edge indices.
* Initially (before the incident begins), all $M$ links are operational, though the graph is not guaranteed to be connected.
* A sequence of $Q$ failure events $e_1, e_2, \dots, e_Q$ occurs in order. Event $e_j$ indicates that link $e_j$ fails.
* **Model assumptions:**
  * Links only fail during the incident and are never restored.
  * Due to duplicate monitoring notifications (*alert storms*), the same link index may appear multiple times in the event log. If link $e_j$ has already failed earlier, a repeated event does not alter the network topology, but an output value for step $j$ must still be produced.
  * The total weight of a connected partition (connected component) is the sum of weights of all servers in it; an isolated server forms a single-vertex partition of weight $w_i$.

After each event $j = 1, 2, \dots, Q$, output the maximum total weight among all connected components in the current topology if it is **at least $K$**, or output `-1` if no component reaches the threshold $K$ (quorum is lost).

## Input Format

* The first line contains four integers $N, M, Q, K$ — the number of servers, the number of links, the number of failure events, and the quorum threshold.
* The second line contains $N$ integers $w_1, w_2, \dots, w_N$ — the server weights.
* Each of the next $M$ lines describes a link: the $i$-th of these lines contains two integers $u_i, v_i$ — the endpoints of link $i$.
* The last line contains $Q$ integers $e_1, e_2, \dots, e_Q$ — the link indices in chronological order of failure.

## Output Format

Print $Q$ lines. The $j$-th line must contain a single integer — the maximum total weight of a connected component after the $j$-th event if that weight is $\ge K$, or `-1` otherwise.

## Constraints

* $2 \le N \le 2 \cdot 10^5$
* $1 \le M \le 2 \cdot 10^5$
* $1 \le Q \le 2 \cdot 10^5$
* $1 \le K \le 10^{15}$
* $1 \le w_i \le 10^9$ for all $1 \le i \le N$
* $1 \le u_i, v_i \le N$, $u_i \ne v_i$ for all $1 \le i \le M$
* $1 \le e_j \le M$ for all $1 \le j \le Q$

> **Note:** The total weight of a connected component can reach $2 \cdot 10^{14}$, exceeding the range of a signed 32-bit integer (`int`). Use a 64-bit integer type (`long` in Java / `long long` in C++).

## Example

### Input
```text
5 5 5 10
4 5 3 6 2
1 2
2 3
3 4
4 5
2 3
2 3 2 5 1
```

### Output
```text
20
12
12
-1
-1
```

### Explanation

1. **Event 1** (link `2` between `2` and `3` fails): redundant link `5` still connects servers `2` and `3`. The entire cluster remains a single component $\{1, 2, 3, 4, 5\}$ of weight $4 + 5 + 3 + 6 + 2 = 20 \ge 10$. Output: `20`.
2. **Event 2** (link `3` between `3` and `4` fails): the cluster splits into $\{1, 2, 3\}$ (weight $12$) and $\{4, 5\}$ (weight $8$). Maximum is $12 \ge 10$. Output: `12`.
3. **Event 3** (duplicate alert for link `2`): link `2` is already down, so the topology is unchanged. Maximum remains $12 \ge 10$. Output: `12`.
4. **Event 4** (redundant link `5` between `2` and `3` fails): components become $\{1, 2\}$ (weight $9$), $\{3\}$ (weight $3$), and $\{4, 5\}$ (weight $8$). Maximum is $9 < 10$ — quorum is lost. Output: `-1`.
5. **Event 5** (link `1` between `1` and `2` fails): the largest component is $\{4, 5\}$ with weight $8 < 10$. Output: `-1`.