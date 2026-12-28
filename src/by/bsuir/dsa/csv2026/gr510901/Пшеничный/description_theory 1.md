# Reverse-Time DSU

## Main Idea

In forward order, `FAIL e` events only delete edges. A standard DSU merges components (`union`) efficiently, but cannot split a component on edge deletion in $O(1)$ time. Since the event log is known offline and failed links never recover, we can **reverse time**:

1. At $t = Q$, only links that never appeared in `FAIL` are active.
2. Walking backward ($i = Q \dots 1$), each `FAIL e` turns into a link restoration — a standard `union(u_e, v_e)`.

## Model and Invariant

The DSU maintains `parent` and `size` arrays (union by size and path compression), plus global counters `components` (initially $N$), `maxSize` ($1$), and `connectedPairs` ($0$).

To handle duplicate `FAIL e` events (in forward time, a link breaks only on its first `FAIL e`), we count `failCount[e]` — total occurrences of `FAIL e`. Walking backward, we decrement `failCount[e]` and call `union(u_e, v_e)` **only when `failCount[e]` reaches $0$**.

**Invariant:** right before processing step $i$ from the end, the DSU contains exactly those edges $e$ with remaining `failCount[e] == 0` (active across steps $1 \dots i$). Parallel edges and self-loops $u_e = v_e$ leave metrics unchanged because `find(u_e) == find(v_e)`.

Merging two distinct components of sizes $s_A$ and $s_B$ adds $s_A \cdot s_B$ connected pairs, so disconnected pairs at any `AUDIT` equal:

$$
\text{connectedPairs} \leftarrow \text{connectedPairs} + s_A \cdot s_B
$$

$$
\text{disconnectedPairs} = \frac{N(N - 1)}{2} - \text{connectedPairs}
$$

## Complexity

- **Time:** $O((N + M + Q)\,\alpha(N))$, where $\alpha$ is the inverse Ackermann function (at most $M$ unions and $Q$ snapshots).
- **Space:** $O(N + M + Q)$.
- **Integer width:** for $N = 200\,000$, both $s_A \cdot s_B$ and $\frac{N(N - 1)}{2} \approx 2 \cdot 10^{10}$ overflow 32-bit `int`, requiring 64-bit `long`.
