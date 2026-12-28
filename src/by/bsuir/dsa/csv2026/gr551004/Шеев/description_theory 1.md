# Short Theory: Segment Tree with Lazy Propagation

## Data structure

The segment tree stores the maximum for the interval represented by each node. For a node $v$ with children $L$ and $R$, the invariant is:

$$
max[v]=\\max(max[L],max[R])
$$

To avoid visiting every element when adding $x$ to a range, the tree uses a lazy value `lazy[v]`. It means that the update has already been included in $max[v]`, but has not yet been passed to the children.

When an update fully covers a node, perform:

$$
max[v]\\mathrel{+}=x,\\qquad lazy[v]\\mathrel{+}=x
$$

Before descending into a partially covered node, propagate its pending value to both children. After the recursive updates, recompute the parent's maximum from its children.

## Correctness

The maximum stored at a node always includes every update that fully covered its interval. If an update fully covers a node, adding the same $x$ to every element increases that interval's maximum by exactly $x$. For partial coverage, pending updates are propagated before descending; recursive calls then correctly modify the affected parts. Recomputing the parent as the maximum of its children restores the invariant.

A maximum query also propagates pending updates before descending. A fully covered node already stores the answer in `max[v]`; when a query intersects both children, the larger child answer is returned. Therefore, every query returns the maximum of the current values in the requested range.

## Complexity

Building the tree takes $O(N)$ time. Each range update and each maximum query visits $O(\\log N)$ nodes, so all operations take:

$$
O(N+Q\\log N)
$$

The tree and lazy arrays use $O(N)$ additional memory. The implementation uses Java `long`, because accumulated updates may exceed the range of a 32-bit integer.
