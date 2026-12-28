Idea
For a segment of operations it is enough to store a pair $(S, P)$:
$S$ — the sum of $a_j$ over the segment;
$P$ — the minimum over non-empty prefix sums of the segment.
For a query $(l, r, b)$ the answer is $m = b + P$, $f = b + S$, where $(S,P)$ is the value for segment $[l, r]$.
Merge (invariant)
For adjacent segments $A$ and $B$ (first $A$, then $B$):
$$S_{AB} = S_A + S_B, \qquad P_{AB} = \min(P_A,; S_A + P_B).$$
A prefix either lies entirely inside $A$, or covers all of $A$ plus a prefix of $B$. The merge is associative but not commutative: tree nodes must be combined strictly left to right. A leaf is $(a_i, a_i)$.
Algorithm
A segment tree over pairs $(S,P)$. A correction updates a leaf and recomputes its ancestors in $O(\log N)$. A query merges the $O(\log N)$ nodes covering $[l, r]$ from left to right.
Complexity: build $O(N)$, each operation $O(\log N)$, total $O((N+Q)\log N)$ time and $O(N)$ memory. The naive solution is $O(NQ) \approx 4\cdot10^{10}$.
Overflow: $|S| \le 2\cdot 10^{14}$, $|b| \le 10^{15}$, so `long long` is enough (32-bit is not).