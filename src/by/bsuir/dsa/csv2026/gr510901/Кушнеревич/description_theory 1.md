# JVM Retained Memory Analysis

## Two searches from the roots

Counting incoming references fails on cycles. Suppose the only path into a cycle $B \to C \to B$ passes through $X$. Once references to $X$ are cleared, both objects still have incoming edges, yet neither is reachable. Conversely, a descendant of $X$ may remain reachable through another root.

Store outgoing edges in adjacency lists. Run breadth-first search (BFS) twice, placing all roots in the queue at the start of each run.

1. Follow every edge to obtain the reachable set $A$.
2. Start with fresh marks and skip every edge whose destination is $X$. This gives the reachable set $B$ after the change. The original graph stays intact.
3. Scan the object IDs and compute
$$
\sum_{i \in A \setminus B} s_i.
$$

## Correctness

The invariant is that every marked vertex is reachable along allowed edges and enters the queue exactly once. Initially only roots are marked. When processing a marked vertex, following an allowed edge extends a valid path. Marking each new vertex before enqueueing it prevents duplicates.

Every reachable vertex is marked by the end. Otherwise, take a path from a root to an unmarked vertex and consider the first unmarked vertex on it. Its predecessor was marked and processed, so the search must have followed the allowed edge to that vertex. This is a contradiction.

Thus the two searches find exactly the reachable sets before and after the change. Their difference excludes both shared objects that still have a path from a root and objects already unreachable. If $X$ was unreachable, no path from a root used it, so the answer is $0$.

## Complexity

Each search processes at most $N$ vertices and examines at most $M$ edges. Including input and summation, time and total space are $O(N+M)$. The queue and marks use $O(N)$ extra space. An iterative search avoids deep recursion. The sum can reach $(200\,000-1)\cdot10^9$ bytes, so use Java `long`.
