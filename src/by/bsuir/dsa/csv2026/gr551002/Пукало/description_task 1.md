# Peak Active Sessions

A load balancer records a log of network sessions. For each of the $N$ sessions, its start timestamp $l_i$ and end timestamp $r_i$ are known (integers in milliseconds). A session is considered active during the half-open interval $[l_i, r_i)$: at time $l_i$ the connection is already open, and at time $r_i$ it is already closed and no longer occupies a slot in the connection pool.

As traffic grows up to $2 \cdot 10^5$ sessions per analysis window, engineers need to estimate the required connection pool size and identify when peak load occurs. A naive check over all pairs of intervals or timestamps runs in $O(N^2)$ time and exceeds the time limit.

Find:

1. The maximum number of concurrently active sessions $M$.
2. The earliest timestamp $t$ at which the number of concurrently active sessions first reaches $M$.

**Assumptions:** all input data is already in memory; timestamps are non-negative; if $l_i = r_i$, the session closes immediately and is not active at any point in time.

### Input Format

* The first line contains an integer $N$ ($0 \le N \le 2 \cdot 10^5$) — the number of sessions in the log.
* Each of the next $N$ lines contains two integers $l_i$ and $r_i$ ($0 \le l_i \le r_i \le 10^{18}$) — the start and end timestamps of the $i$-th session.

### Output Format

Output two space-separated integers: the maximum number of concurrently active sessions $M$ and the earliest timestamp $t$ where this maximum is reached.

If there are no active sessions ($N = 0$ or $l_i = r_i$ for every session), output `0 0`.

### Constraints

* $0 \le N \le 2 \cdot 10^5$
* $0 \le l_i \le r_i \le 10^{18}$
* Use a 64-bit integer type (`long long` in C++, `long` in Java, `int64` in Go / Rust) to store timestamps.
* Time limit: $1.0\text{ s}$.
* Memory limit: $256\text{ MB}$.

### Examples

**Example 1**

Input:

```text
4
1 5
2 6
5 8
1 3
```

Output:

```text
3 2
```

Explanation:

* At $t = 1$, sessions $[1, 5)$ and $[1, 3)$ open — $2$ active sessions.
* At $t = 2$, session $[2, 6)$ opens — $3$ active sessions (maximum $M = 3$ is reached for the first time).
* At $t = 3$, session $[1, 3)$ closes — $2$ active sessions.
* At $t = 5$, session $[1, 5)$ closes first ($1$ active), then $[5, 8)$ opens ($2$ active).

**Example 2**

Input:

```text
2
10 10
5 5
```

Output:

```text
0 0
```