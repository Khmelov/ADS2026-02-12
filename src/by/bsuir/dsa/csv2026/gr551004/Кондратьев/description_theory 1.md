# Short Theory

## Segment Tree

A segment tree stores aggregated information about array ranges. In this problem, each node stores the sum of the elements in its corresponding interval.

If a node represents the interval $[L, R]$, its value is:

$$
sum = \sum_{i=L}^{R} A_i
$$

A leaf stores the corresponding array element. An internal node stores the sum of its two children.

## Lazy Propagation

A basic segment tree cannot efficiently update a large interval if every change is immediately propagated to all its elements.

To avoid this, we use a `lazy` array. The value `lazy[v]` stores an addition that has already been included in the sum of node `v`, but has not yet been passed to its children.

If a value $x$ is added to an interval of length $len$ fully covered by a node, its sum changes as follows:

$$
sum_v \leftarrow sum_v + x \cdot len
$$

The pending addition is updated as follows:

$$
lazy_v \leftarrow lazy_v + x
$$

Before descending recursively into child nodes, the pending addition is passed to them. The current node's `lazy` value is then reset to zero.

## Range Sum Query

A range sum query has three possible cases:

1. The queried interval exactly matches the node interval — return the stored sum.
2. The queried interval does not intersect the node interval — return $0$.
3. The intervals partially intersect — propagate the pending update to the children and recursively sum their results.

## Invariant and Correctness

The data structure maintains the following invariant: the sum stored at each node accounts for every update applied to the entire interval represented by that node. A pending addition represents only changes that still need to be passed to the node's children.

When an update fully covers a node's interval, increasing its sum by $x \cdot len$ is exactly equivalent to increasing each of its $len$ elements by $x$. For partial coverage, the algorithm descends to the children, processes the intersections, and recomputes the parent sum as the sum of its two children.

Therefore, after every operation, the tree stores correct interval sums, and each query returns the sum of exactly the elements in the requested range.

## Complexity Analysis

- Building the tree: $O(N)$.
- One range update: $O(\log N)$.
- One range sum query: $O(\log N)$.
- Processing all operations: $O(N + Q \log N)$.
- Memory: $O(N)$.

For $N, Q \le 2 \cdot 10^5$, this solution is suitable for reasonable time and memory limits.