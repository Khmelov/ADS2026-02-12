# Brief Theory

## Reduction to range operations

A request fits into the whole period if and only if it fits into the busiest minute:

$$\max_{t \in [l, r]} busy(t) + k \le C$$

Idle capacity is expressed through the sum of busy servers:

$$\sum_{t=l}^{r} \bigl(C - busy(t)\bigr) = C \cdot (r - l + 1) - \sum_{t=l}^{r} busy(t)$$

So we need three operations on the array $busy$: add a number on a range, find the maximum on a range, and find the sum on a range.

Processing all reservations in advance, for example with a difference array, is impossible: the decision on each request depends on which requests were accepted before it.

## Segment tree

The root of the tree covers minutes $[1, T]$, the children of each node cover the left and right halves of its segment, and the leaves cover single minutes. For a node $v$ with a segment of length $len_v$, we store:

- $max_v$ — the maximum of $busy$ on the node's segment;
- $sum_v$ — the sum of $busy$ on the node's segment;
- $add_v$ — the value added to the whole segment of the node and not passed to its children.

**Invariant.** The values $max_v$ and $sum_v$ include all additions made at node $v$ itself and in its subtree, but do not include $add$ of its ancestors. For an internal node with children $L$ and $R$:

$$max_v = add_v + \max(max_L, max_R)$$

$$sum_v = add_v \cdot len_v + sum_L + sum_R$$

## Operations

**Adding $k$ on $[l, r]$.** If the node's segment lies entirely inside $[l, r]$, increase $max_v$ and $add_v$ by $k$ and $sum_v$ by $k \cdot len_v$, and do not go deeper. If the segments do not intersect, do nothing. Otherwise, process the children and recalculate the node using the invariant formulas.

**Maximum and sum on $[l, r]$.** If the node's segment lies entirely inside $[l, r]$, take the stored value. If it is partially covered, combine the children's answers and account for the node's own addition: add $add_v$ to the maximum, and add $add_v$ multiplied by the length of the intersection of the node's segment with $[l, r]$ to the sum.

**Processing commands.** For `RESERVE`, find the maximum on $[l, r]$ and, if the request fits, add $k$. For `IDLE`, find the sum and subtract it from $C \cdot (r - l + 1)$.

## Correctness

The invariant holds after each addition: in a fully covered node, every value grows by exactly $k$, and the ancestors are recalculated using the formulas. During a query, the ancestors' additions are applied along the path from the root, so each addition is counted exactly once. Therefore, the maximum and the sum are computed correctly, and the answer to each command follows from the two formulas at the beginning.

## Complexity

At most two nodes on each tree level are partially covered, so every operation takes $O(\log T)$.

- Time: $O(T + Q \log T)$ instead of $O(Q \cdot T)$ when scanning the array.
- Memory: $O(T)$.

The sum on a range can reach $525\,600 \cdot 10^9$, so 64-bit numbers are required. The products $k \cdot len_v$ and $C \cdot (r - l + 1)$ must also be computed in a 64-bit type.