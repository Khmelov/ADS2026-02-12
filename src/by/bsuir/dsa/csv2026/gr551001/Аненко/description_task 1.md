# WAL Replication Bandwidth Sizing

## Problem Context

In a distributed relational database (such as PostgreSQL), the primary node sequentially generates **WAL (Write-Ahead Log)** segments as transactions are processed. To guarantee fault tolerance, a replication daemon streams these segments over a dedicated network link to a standby replica.

According to the SLA (RPO — *Recovery Point Objective*), the replication lag of every segment must not exceed $D$ seconds: if a segment is generated on the primary at time $t_i$, its transfer to the standby must finish no later than $t_i + D$.

During peak traffic, segments arrive in bursts and accumulate in the transmission queue. Sizing the link based only on individual segments ($\max_i \lceil s_i / D \rceil$) underestimates the required bandwidth because it ignores queueing delay, while checking all possible burst intervals takes $O(N^2)$ time and times out on daily production logs ($N \le 2 \cdot 10^5$).

Given a historical log of WAL segment arrivals, determine the minimum integer link bandwidth $B$ (in KB/s) sufficient to satisfy the SLA without exceeding the physical network interface capacity $B_{\max}$.

## Formal Model and Assumptions

You are given $N$ WAL segments ordered by non-decreasing generation timestamps: $t_1 \le t_2 \le \dots \le t_N$. Segment $i$ has size $s_i$ KB.

We assume that:
- the channel operates strictly in FIFO order (transfer of segment $i$ cannot start before its generation time $t_i$ and cannot start before segment $i - 1$ finishes transferring);
- packet header overhead, network RTT, and switching latency between segments are negligible;
- at a constant bandwidth $B$ KB/s, transferring a segment of size $s_i$ KB takes exactly $\frac{s_i}{B}$ seconds (continuous time).

Formally, the transfer completion time $C_i$ of each segment $i \in \{1, \dots, N\}$ is defined recursively as:
$$C_0 = 0, \qquad C_i = \max(C_{i-1}, t_i) + \frac{s_i}{B}$$

Find the minimum **integer** $B \in [1, B_{\max}]$ such that for all $i = 1, \dots, N$:
$$C_i \le t_i + D$$

If even $B_{\max}$ violates the SLA for at least one segment, output `-1`.

## Input Format

The first line contains three integers $N$, $D$, and $B_{\max}$ — the number of WAL segments, the maximum allowed replication lag (in seconds), and the maximum available link bandwidth (in KB/s).

Each of the next $N$ lines contains two integers $t_i$ and $s_i$ — the generation timestamp of the $i$-th segment (in seconds) and its size (in KB).

## Output Format

Output a single integer — the minimum sufficient bandwidth $B$ (in KB/s), or `-1` if meeting the SLA within $B_{\max}$ is impossible.

## Constraints

- $1 \le N \le 2 \cdot 10^5$
- $1 \le D \le 10^9$
- $1 \le B_{\max} \le 10^9$
- $0 \le t_1 \le t_2 \le \dots \le t_N \le 10^9$ (duplicate timestamps $t_i = t_{i+1}$ are allowed)
- $1 \le s_i \le 10^9$

## Examples

### Example 1

**Input:**
```text
5 2 200
0 100
1 100
2 100
3 100
4 100
```

**Output:**
```text
84
```

**Explanation:**
A single segment would only need $100 / 2 = 50$ KB/s, but $500$ KB arrive over $[0, 4]$ and must finish by $t_5 + D = 4 + 2 = 6$. At $B = 83$ KB/s, transfer ends at $500 / 83 \approx 6.024 > 6$ (SLA violation). At $B = 84$ KB/s, all 5 segments finish by $500 / 84 \approx 5.952 \le 6$.

### Example 2

**Input:**
```text
4 3 100
0 60
1 60
20 90
21 60
```

**Output:**
```text
38
```

**Explanation:**
The first burst ($120$ KB) must finish by $1 + 3 = 4$, requiring $30$ KB/s. By $t_3 = 20$, the channel is idle. The second burst ($90 + 60 = 150$ KB) starts at $t = 20$ and must finish by $21 + 3 = 24$ (within $4$ seconds), requiring at least $\lceil 150 / 4 \rceil = 38$ KB/s.
