# Stable Cluster Utilization Interval

A compute cluster's telemetry system records $N$ consecutive measurements of total CPU utilization. Before automatically scaling the cluster or migrating workers, the orchestrator looks for the longest stretch in which utilization stayed within the allowed spread.

A contiguous interval of measurements $[l, r]$, where $1 \le l \le r \le N$, is stable if

$$
\max_{l \le i \le r} u_i - \min_{l \le i \le r} u_i \le D,
$$

where $u_i$ is the CPU utilization in measurement $i$ and $D$ is the maximum allowed spread. Find the maximum length $r-l+1$ of a stable interval.

## Input

The first line contains two integers $N$ and $D$ ($1 \le N \le 2 \cdot 10^5$, $0 \le D \le 10^9$).

The second line contains $N$ integers $u_1, u_2, \ldots, u_N$ in measurement order ($0 \le u_i \le 10^9$).

## Output

Print one integer, the maximum length of a stable interval.

## Example 

**Input**

```text
7 3
12 14 15 12 19 18 17
```

**Output**

```text
4
```

The spread of interval $[1, 4]$ is $15-12=3$. Every interval of length $5$ contains the measurements $12$ and $19$, so its spread exceeds $D$.