# Short Theory

## Reduction to binary search on the answer

Define the predicate

$$
F(C) = \text{«on this trace the number of rejected queries with capacity } C \text{ does not exceed } K\text{».}
$$

**Key observation — monotonicity.** If $C_1 \le C_2$, then $F(C_1) \Rightarrow F(C_2)$. Indeed, run both simulations in parallel and maintain the invariant

$$
\text{tokens}_{C_1}(t) \le \text{tokens}_{C_2}(t) \quad \text{for all } t.
$$

- Initially $\text{tokens}_{C_1} = C_1 \le C_2 = \text{tokens}_{C_2}$.
- Refill: $\text{tokens} \leftarrow \min(C,\ \text{tokens} + R \cdot \Delta t)$. The map $\min(C, \cdot)$ is monotone in both arguments, so the invariant holds.
- On a query: if it is served in scenario $C_1$ (i.e., $\text{tokens}_{C_1} \ge 1$), then $\text{tokens}_{C_2} \ge 1$, so it is also served in $C_2$. Hence every query served under $C_1$ is served under $C_2$: $\text{rejections}(C_2) \le \text{rejections}(C_1)$.

Thus the feasible set is a ray $[C^*, +\infty) \cap \mathbb{Z}$, and the minimum $C^*$ can be found by binary search.

Search bounds:
- $C^* \ge 1$ (capacity is positive by definition);
- $C^* \le N$ is always achievable: with $C = N$ the bucket holds enough tokens to serve all $N$ queries, so there are no rejections regardless of $R$.

So binary search over $C \in [1, N]$: $\lceil \log_2 N \rceil \le 18$ iterations.

## Checking $F(C)$ — token bucket simulation

For a fixed $C$ the system is deterministic, so $F(C)$ is checked in a single pass:

$$
\begin{aligned}
&\text{tokens} \leftarrow C,\quad \text{lastTime} \leftarrow t_1,\quad \text{rej} \leftarrow 0 \\
&\text{for } i = 1 \dots N: \\
&\quad \Delta \leftarrow t_i - \text{lastTime},\quad \text{lastTime} \leftarrow t_i \\
&\quad \text{tokens} \leftarrow \min\!\big(C,\ \text{tokens} + R \cdot \Delta\big) \\
&\quad \text{if } \text{tokens} \ge 1: \text{tokens} \leftarrow \text{tokens} - 1 \\
&\quad \text{else}: \text{rej} \leftarrow \text{rej} + 1;\ \text{if } \text{rej} > K:\ \text{return false} \\
&\text{return true}
\end{aligned}
$$

Note the order: **refill first, then consume**, and during refill you must **cap** the sum at $C$ — otherwise the whole point of bounded capacity is lost.

## Complexity

- Check $F(C)$: $O(N)$ time, $O(1)$ extra memory.
- Binary search: $O(\log N)$ checks.
- **Total:** $O(N \log N)$ time, $O(N)$ memory (for the array $t$).

For $N = 2 \cdot 10^5$ this is $\approx 3.6 \cdot 10^6$ operations — a fraction of a second.

## Common pitfalls

1. **Order of operations.** Refill must happen **before** consumption. Otherwise a query at $t_i$ "sees" tokens that haven't been credited yet.
2. **Forgetting the cap.** Without `min(C, ...)` the bucket accumulates "excess" tokens and overestimates what the limiter can actually do.
3. **Using $\Delta t = t_1$ on the first query.** Wrong: the bucket is already full before the first query, so there's nothing to refill "for time before $t_1$". Correct: $\Delta t = 0$ for $i = 1$.
4. **32-bit overflow.** $R \cdot \Delta t$ can reach $10^{15}$; use `long` in Java. Especially easy to blow up in `int` if `R` and `delta` are also `int`.
5. **Wrong binary-search range.** Searching $[0, N]$ and getting answer $0$ (a capacity of $0$ is meaningless); or searching $[1, \sum a_i]$ and wasting iterations. Correct: $[1, N]$.
6. **Confusing "bucket became empty" with "query rejected".** We count **rejections**, not "emptying events"; a bucket can empty many times while still serving every query (as long as it refills in time).