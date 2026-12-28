When solving range query problems with updates, the first instinct is to use a plain array or prefix sums. However, both approaches hit a critical bottleneck:

- **Naive array:** updating an element takes $O(1)$, but counting healthy instances in $[L, R]$ requires a linear scan in $O(N)$. For $Q = 2 \cdot 10^5$ and $N = 2 \cdot 10^5$, this results in $O(N \cdot Q) \approx 4 \cdot 10^{10}$ operations — a guaranteed Time Limit Exceeded.
- **Prefix sums:** answering a $[L, R]$ query takes $O(1)$, but any point update forces recomputing a suffix of the array in $O(N)$, degrading back to $O(N \cdot Q)$.

To make both operations fast, we store precomputed aggregates over a hierarchical family of subsegments rather than all prefixes — a **Segment Tree**.

## Problem Reduction

Since the threshold $K$ remains fixed throughout execution, the exact connection count $a_i$ is irrelevant; only whether it exceeds $K$ matters. We map each instance $i$ to a binary indicator:

$$
b_i = \begin{cases} 1, & \text{if } a_i \le K, \\ 0, & \text{if } a_i > K. \end{cases}
$$

The problem then reduces to two standard operations on $b_1, \dots, b_N$:
- query `1 idx val` $\rightarrow$ set $b_{\text{idx}} \leftarrow [\text{val} \le K]$;
- query `2 L R` $\rightarrow$ compute the range sum $\sum_{i=L}^{R} b_i$.

## Tree Structure and Invariant

We build a binary segment tree over $b$, stored in a flat 1-indexed array `tree`:

- The root ($v = 1$) covers the entire cluster $[1, N]$.
- If node $v$ covers $[tl, tr]$ with $tl < tr$ and midpoint $tm = \lfloor (tl + tr) / 2 \rfloor$, its left child $2v$ covers $[tl, tm]$ and its right child $2v + 1$ covers $[tm + 1, tr]$.

**Key invariant:** every node $v$ covering $[tl, tr]$ always stores the exact count of healthy instances in that subsegment:

$$
\text{tree}[v] = \sum_{i=tl}^{tr} b_i
$$

For leaves ($tl = tr$), $\text{tree}[v] = b_{tl}$, and for internal nodes, $\text{tree}[v] = \text{tree}[2v] + \text{tree}[2v + 1]$.

## Correctness and Implementation Details

- **Point update (`update`):** modifying instance $\text{idx}$ changes a single leaf. All other leaves remain intact, so the invariant can only be violated along the ancestor path from that leaf to the root. Recomputing $\text{tree}[v] = \text{tree}[2v] + \text{tree}[2v + 1]$ bottom-up restores the invariant completely.
- **Range query (`query`):** at each tree level, $[L, R]$ can partially overlap at most two boundary nodes (left and right). Every node strictly between them either lies completely inside $[L, R]$ (returning $\text{tree}[v]$ immediately) or is completely disjoint from it. Since these canonical segments partition $[L, R]$ without overlaps, summing their values yields the exact answer.
- **Array size for `tree`:** when $N$ is not a power of two, the bottom levels are sparse and the rightmost leaf index can approach $4N$. Allocating $4N + 4$ elements avoids `ArrayIndexOutOfBoundsException` without padding $N$ to a power of two.
- **Data types:** any range sum is bounded by $N \le 2 \cdot 10^5$, which comfortably fits in a 32-bit `int` (no `long` needed, saving memory and improving cache locality).

## Complexity Analysis

- **Construction (`build`):** visits each node once. Since there are fewer than $4N$ nodes, building takes $O(N)$ time.
- **Query and update (`query`, `update`):** the tree height is $\lceil \log_2 N \rceil$. An update visits one node per level, taking $O(\log N)$ time. A range query branches into at most two boundary nodes per level, visiting at most $4 \lceil \log_2 N \rceil$ nodes — also $O(\log N)$ time.
- **Total complexity:** $O(N + Q \log N)$ time and $O(N)$ auxiliary space. For $N, Q \le 2 \cdot 10^5$, the program executes roughly $2 \cdot 10^5 \cdot 18 \approx 3.6 \cdot 10^6$ basic operations, finishing in a fraction of a second.