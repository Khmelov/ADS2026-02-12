The problem asks for a minimum-weight cover of the half-open interval $[0, T)$ using a given set of half-open intervals $[l_i, r_i)$.

## Dynamic Programming Model

Let $dp[x]$ denote the minimum time required to cover the prefix $[0, x)$. Initially, $dp[0] = 0$, and $dp[x] = +\infty$ for all $x > 0$.

Sort all segments in non-decreasing order of their right endpoint $r_i$. When processing segment $[l_i, r_i)$ with cost $w_i$, we can extend any already covered prefix $[0, x)$ where $l_i \le x \le r_i$ without introducing a gap:

$$
dp[r_i] = \min\left(dp[r_i], \min_{l_i \le x \le r_i} dp[x] + w_i\right)
$$

**Correctness.** Since segments are processed in non-decreasing order of $r_i$, all optimal prefix covers ending at any $x \le r_i$ using earlier segments have already been computed. Taking the minimum over $x \in [l_i, r_i]$ ensures a continuous, gap-free transition.

## Optimization to $O(N \log N)$

Since $T$ can be up to $10^9$, allocating an array of size $T$ is infeasible. However, $dp[x]$ only updates at $0$ and the right endpoints $r_i$, so there are at most $N + 1$ relevant coordinates.

We maintain these states $(x, dp[x])$ in a balanced search tree (`TreeMap` in Java or `std::map` in C++).

**Pareto-Optimality Invariant.** Suppose two states satisfy $x_1 < x_2$ and $dp[x_1] \ge dp[x_2]$. Then state $x_1$ is dominated and useless: covering the longer prefix $[0, x_2)$ costs no more than covering $[0, x_1)$, so $x_1$ can never yield a better transition than $x_2$.

By maintaining only states where the cost strictly increases with the coordinate:

$$
x_1 < x_2 \implies dp[x_1] < dp[x_2]
$$

the minimum $\min_{x \ge l_i} dp[x]$ is always found at the smallest key $x \ge l_i$ (`ceilingEntry(l_i)`). Whenever a new state $(r_i, dp[r_i])$ is inserted, all entries to its left with cost $\ge dp[r_i]$ are removed.

## Complexity and Data Types

- **Time Complexity:** Sorting the segments takes $O(N \log N)$. Each of the $N$ segments performs one lower-bound lookup in $O(\log N)$, and each inserted point is deleted at most once across the entire run (amortized $O(\log N)$ per step), giving $O(N \log N)$ total time.
- **Space Complexity:** $O(N)$ to store the segments and tree states.
- **Integer Overflow:** The total cost can reach $N \cdot \max w_i \approx 2 \cdot 10^{14}$, overflowing a 32-bit `int`; a 64-bit signed integer (`long` in Java / `long long` in C++) must be used.
