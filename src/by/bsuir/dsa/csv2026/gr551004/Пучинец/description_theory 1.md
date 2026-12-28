## Segment Tree over a "Sum + Minimum Prefix" Pair

**Problem with the naive approach.** An audit is a scan over $[l, r]$ in $O(r - l + 1)$, which gives $O(nq) \approx 4 \cdot 10^{10}$ in total — a time limit exceeded. Prefix sums $P_k$ with a sparse table give $\min P_k$ in $O(1)$, but a correction of $a_i$ changes all $P_k$ for $k \ge i$, so a rebuild costs $O(n)$. A Fenwick tree cannot compute minimums. We need a structure with $O(\log n)$ update and query.

**Model.** For a segment $[L, R]$ store a pair $(S, M)$:

- $S = \sum_{j=L}^{R} a_j$ — the segment sum;
- $M = \min_{L \le k \le R}\sum_{j=L}^{k} a_j$ — the minimum over non-empty prefixes.

A leaf is $(a_i, a_i)$. Merging a left $(S_1, M_1)$ and a right $(S_2, M_2)$ segment:
$$S = S_1 + S_2, \qquad M = \min(M_1,\; S_1 + M_2).$$
The minimal prefix either lies entirely in the left half, or passes the whole left half and continues into the right one.

**Query.** The segment $[l, r]$ is split into $O(\log n)$ nodes that must be merged **strictly left to right** (the merge is not commutative). The answer is $m = b + M$ of the resulting pair.

**Correctness (invariant).** Every node holds $(S, M)$ equal to the value for its segment under the current array $a$. A correction of $a_i$ recomputes only the $O(\log n)$ nodes on the path from the leaf to the root. The merge is associative, so how nodes are grouped in a query does not matter, only their left-to-right order does.

**Complexity.** Build is $O(n)$, each operation is $O(\log n)$, total $O((n + q)\log n)$ time and $O(n)$ memory. Values of $|S|$ reach $2 \cdot 10^{14}$ and $b$ reaches $10^{14}$, so `long` is required.