## Solution Idea and Mathematical Model

The problem combines **binary search on the answer** with **shortest-path computation in a directed non-negatively weighted graph** (Dijkstra's algorithm).

Let $G = (V, E)$ be a directed multigraph with $N$ vertices and $M$ arcs, where each arc $e = (u, v) \in E$ has capacity $c(e)$ and transit time $l(e) \ge 0$. For a fixed batch size $B$, define the subgraph of usable routes $G_B = (V, E_B)$ consisting only of arcs that can carry the entire batch:
$$E_B = \{ e \in E \mid c(e) \ge B \}.$$

Let $d_B(1, N)$ be the minimum total transit time of a directed path from vertex $1$ to vertex $N$ in $G_B$ (or $+\infty$ if $N$ is unreachable from $1$). Feasibility of batch size $B$ is captured by the predicate:
$$P(B) \equiv \bigl(d_B(1, N) \le T_{\max}\bigr).$$

### Monotonicity Proof (Invariant)

Increasing the batch size from $B_1$ to $B_2$ ($B_1 < B_2$) shrinks the set of usable arcs: $E_{B_2} \subseteq E_{B_1}$. Any valid route in $G_{B_2}$ remains valid in $G_{B_1}$, so the shortest transit time is non-decreasing:
$$d_{B_1}(1, N) \le d_{B_2}(1, N).$$

Hence, $P(B)$ is monotonic:
- if $P(B_2)$ holds, then $P(B_1)$ holds for every $B_1 < B_2$;
- if $P(B_1)$ fails, then $P(B_2)$ fails for every $B_2 > B_1$.

Therefore, the set of feasible batch sizes forms a contiguous prefix $[1, B^*]$ (or is empty if $P(1)$ fails).

### Algorithm and Complexity Analysis

1. **Search space compression:** The optimal batch size $B^*$ must equal the capacity $c_i$ of some route in the network (otherwise $B^*$ could be increased to the next route capacity without altering $G_B$). Sort all $c_i$ values and deduplicate them into an array of length at most $M$.
2. **Binary search:** At each step, test the middle candidate $B_{\text{mid}}$ from the sorted unique capacities using $P(B_{\text{mid}})$.
3. **Feasibility check (Dijkstra's algorithm):** Run binary-heap Dijkstra starting at node $1$, traversing only arcs with $c_i \ge B_{\text{mid}}$. Return `true` immediately when vertex $N$ is popped with distance $\le T_{\max}$, and terminate early with `false` as soon as the popped distance exceeds $T_{\max}$.

- **Time Complexity:** $O\bigl(\log M \cdot (N + M) \log N\bigr)$. For $N = 10^5, M = 2 \cdot 10^5$, at most $\lceil \log_2(2 \cdot 10^5) \rceil = 18$ Dijkstra runs are required, running in $\approx 0.25\text{–}0.45\text{ s}$ in Java.