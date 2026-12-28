## Idea: a segment tree with a "minimum prefix"

For a segment of elements $a_l, \dots, a_r$ define two values:

- $S$ — the sum of the elements of the segment;
- $M$ — the minimum of the prefix sums $a_l,\ a_l + a_{l+1},\ \dots,\ a_l + \dots + a_r$ (the prefix is non-empty).

The answer to a query $(l, r, b)$ equals $b + M$ for the segment $[l, r]$, because $\min_k (b + P_k) = b + \min_k P_k$.

**Merging two adjacent segments.** Let the left half have $(S_L, M_L)$ and the right half $(S_R, M_R)$. Then for their union:

$$S = S_L + S_R, \qquad M = \min(M_L,\ S_L + M_R).$$

A prefix either ends inside the left part (minimum $M_L$) or covers the whole left part and continues into the right one (then $S_L$ is added to the prefix sums of the right part).

The merge operation is associative, so it fits a segment tree.

## Algorithm

1. Build a segment tree over the array; every node stores a pair $(S, M)$. In a leaf, $S = M = a_i$.
2. Operation `1 i x`: replace the value in the leaf and recompute the pairs along the path to the root.
3. Operation `2 l r b`: split $[l, r]$ into $O(\log N)$ tree nodes, merge their pairs left to right using the merge formula, and print $b + M$.

**Invariant:** in every node the pair $(S, M)$ corresponds to the current values $a_i$ on its segment.

## Complexity

- Build: $O(N)$.
- One operation: $O(\log N)$.
- Total: $O(N + Q \log N)$ time, $O(N)$ memory.

The naive solution takes $O(NQ)$. A plain scan or sorting does not help here: the data changes between queries and the answer depends on the order of elements.

## Overflow

A sum of up to $2 \cdot 10^5$ values of up to $10^9$ reaches $2 \cdot 10^{14}$, and $b$ is up to $10^{14}$. This does not fit into a 32-bit `int`, so a 64-bit type (`long` in Java) is required.