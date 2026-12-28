# First-Fit Container Cluster Scheduler

## Context

A container orchestration cluster (Kubernetes / Nomad) runs $N$ compute nodes ($1 \dots N$) grouped into availability zones — contiguous ranges $[l, r]$. To reduce memory fragmentation and keep trailing racks idle for scale-down, the scheduler uses a **First-Fit** policy: a new container targeting zone $[l, r]$ is placed on the node with the **smallest index** $k \in [l, r]$ that has enough free RAM. Meanwhile, the autoscaler queries $[l, r]$ for total and single-node maximum free RAM: even with ample total memory, fragmentation can block a large container.

At $N, Q \le 2 \cdot 10^5$, linearly scanning $[l, r]$ takes $O(N \cdot Q) \approx 4 \cdot 10^{10}$ operations and causes scheduler timeouts. Implement an $O(N + Q \log N)$ solution.

## Formal Statement

There are $N$ nodes with initial free RAM $\text{free}[i] = C_i$ KiB ($1 \le i \le N$) and no active containers. Process $Q$ events:

1. `ALLOC id req l r` — find the **smallest** $k \in [l, r]$ with $\text{free}[k] \ge \text{req}$. If found: set $\text{free}[k] \leftarrow \text{free}[k] - \text{req}$, mark $\text{id}$ active on node $k$ with size $\text{req}$, and output $k$. Otherwise leave state unchanged and output `-1`.
2. `FREE id` — if container $\text{id}$ is active on node $k$ with size $\text{req}$: set $\text{free}[k] \leftarrow \text{free}[k] + \text{req}$ and remove $\text{id}$ from active containers. Otherwise (unknown, rejected, or already freed) ignore it (idempotent). Produces no output.
3. `STATS l r` — output two space-separated integers $\text{sumFree}$ and $\text{maxFree}$:

$$
\text{sumFree} = \sum_{i=l}^{r} \text{free}[i], \qquad \text{maxFree} = \max_{l \le i \le r} \text{free}[i]
$$

**Assumptions.** Each container runs atomically on one node; CPU/disk/network are ignored; $\text{free}[i]$ changes only via `ALLOC`/`FREE`; events are processed sequentially; all `id` values in `ALLOC` are pairwise distinct.

## Input and Output Format

- **Input:** line 1 — $N, Q$; line 2 — $C_1, \dots, C_N$; next $Q$ lines — events (`ALLOC id req l r`, `FREE id`, `STATS l r`).
- **Output:** for each `ALLOC` — $k$ or `-1` on its own line; for each `STATS` — `sumFree maxFree` on its own line; `FREE` outputs nothing.

## Constraints

- $1 \le N, Q \le 2 \cdot 10^5$; $0 \le C_i \le 10^9$; $1 \le \text{id}, \text{req} \le 10^9$; $1 \le l \le r \le N$.
- All `ALLOC` `id`s are distinct; at least one `ALLOC` or `STATS` event exists.
- $\text{sumFree} \le 2 \cdot 10^{14} > 2^{31} - 1$ — use 64-bit integers (`long` / `long long`).
- Limits: $2.0$ s, $256$ MB.

## Examples

### Example 1

**Input:**
```text
5 8
100 250 180 400 120
ALLOC 101 150 1 5
ALLOC 102 180 1 3
STATS 1 3
ALLOC 103 150 1 3
FREE 103
FREE 101
ALLOC 104 200 1 4
STATS 1 5
```

**Output:**
```text
2
3
200 100
-1
2
670 400
```

*Explanation:* after `ALLOC 101` (node $2$) and `ALLOC 102` (node $3$), free RAM is $[100, 100, 0, 400, 120]$. On $[1, 3]$, sum is $200$ but max is $100$, so `ALLOC 103` ($150$) fails due to fragmentation and `FREE 103` is ignored. `FREE 101` restores node $2$ to $250$, allowing `ALLOC 104`.

### Example 2

**Input:**
```text
3 7
1000000000 0 1000000000
STATS 1 3
ALLOC 10 1000000000 2 3
ALLOC 20 1 2 3
FREE 10
FREE 10
FREE 999
STATS 1 3
```

**Output:**
```text
2000000000 1000000000
3
-1
2000000000 1000000000
```

*Explanation:* node $2$ has $0$ RAM, `ALLOC 10` fills node $3$, and `ALLOC 20` is rejected. Duplicate `FREE 10` and unknown `FREE 999` are ignored (no double-free).