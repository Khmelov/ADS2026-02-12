In **Configuration Delivery Over Phased Slots**, running standard Dijkstra over vertices $1 \dots N$ has an unpleasant catch: the same node can be reached at different times and land on different phase slots $r_i \in [0, K)$. If you do not distinguish the time remainder modulo $K$ or get the slot offset wrong, the algorithm picks the wrong send time and gets `WA`.

An event where we arrive at the same vertex with a different phase remainder and overwrite or miss the needed send slot breaks the rest of the path. Suppose we are looking for the earliest arrival time at target vertex $T$. Clearly, if we lose the needed remainder modulo $K$ or forget the $+1$ transmission step, we miss the optimal route and get `WA`. How large and careful does the state space need to be so we do not slip up?

## Schedule and State Space

*Rule of thumb:* instead of a single vertex $u$, a state in the expanded graph should be a pair `(u, rem)`, where `rem = t_avail % K`. With $N \le 5 \cdot 10^4$ and $K \le 20$, there are at most $10^6$ such states, so Dijkstra runs in reasonable time.

A channel $(u_i, v_i, r_i)$ is available for sending only at times $t_{\text{send}} \ge t_{\text{avail}}$ that satisfy $t_{\text{send}} \bmod K = r_i$. Transmission takes $1$ time unit, so the packet arrives at vertex $v_i$ at:

$$t_{\text{arr}} = t_{\text{send}} + 1$$

It is also worth keeping the start and edge cases in mind:

- At $t = 0$, the starting node $S$ is ready to send with remainder $0 \bmod K$, while intermediate nodes become ready upon packet arrival.
- When $S = T$, at least one edge must be traversed — we cannot stop at the start with `0`, we have to wait for a real arrival back at $T$ after leaving $S$.
- Timestamps should be stored in 64-bit integer types (`long`, `int64`, `BigInt` in JS; arbitrary-precision `int` in Python), and `INF` should have headroom (such as `Long.MAX_VALUE / 4` or `10**30`) to avoid overflow on addition.

Meanwhile, stale entries for the same pair `(u, rem)` can accumulate in the priority queue, so popping checks `curT == dist[u][rem]` and discards outdated states immediately.