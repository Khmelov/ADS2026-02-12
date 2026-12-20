# Dynamic Programming and Transition Optimization

## Key model

### Prefix dynamic programming

When partitioning a sequence into contiguous groups, it is convenient to consider its prefixes. Let $dp[i]$ be the minimum cost of processing the first $i$ elements, and let $c(j,i)$ be the cost of a single group containing elements $j$ through $i$, inclusive. An empty prefix costs nothing, so $dp[0]=0$.

Let $J_i$ be the set of valid starting indices of the last group. Then

$$
dp[i]=\min_{j\in J_i}\bigl(dp[j-1]+c(j,i)\bigr).
$$

We assume that group costs are additive, group validity is independent, and every prefix under consideration admits a partition. In particular, the last condition holds if every element is valid as a group on its own.

### Transition optimization

Sometimes a group cost can be expressed as the sum of two terms, each depending on only one boundary:

$$
c(j,i)=f(i)+g(j).
$$

If the valid starting indices form a nonempty range $[k_i,i]$, the original transition can be rewritten as follows:

$$
\begin{aligned}
v_j&=dp[j-1]+g(j),\\
dp[i]&=f(i)+\min_{k_i\le j\le i}v_j.
\end{aligned}
$$

Computing a state thus reduces to inserting one value and finding a range minimum. If $k_i$ is nondecreasing, the left boundary can be maintained using two pointers: the starting index moves right while the current candidate is invalid.

### Segment tree

A segment tree represents an array as a hierarchy of ranges. The root represents the entire array, each internal range is divided into two parts, and leaves represent individual elements. For minimum queries, a node stores the minimum over its range:

$$
t_u=\min(t_{2u},t_{2u+1}),
$$

where $u$ is the index of an internal node when the root is numbered one. A point update changes a leaf and recomputes its ancestors. A minimum query combines the values of nodes whose disjoint ranges cover the requested interval.

In optimized dynamic programming, a point update inserts $v_i$ before computing $dp[i]$, followed by a minimum query over $[k_i,i]$. Since all required candidates have already been inserted, the tree invariant ensures that the transition is exact.

### Monotonic queue

If both boundaries of the minimum query range move only to the right, candidates can be stored in a double-ended queue (deque). When a new index $j$ is inserted, indices with values greater than or equal to $v_j$ are removed from the back. Indices outside the left boundary are removed from the front. The minimum is available at the front.

## Invariant

For dynamic programming, before computing $dp[i]$, all states $dp[0],\ldots,dp[i-1]$ contain the optimal costs of their respective prefixes. Since $j\le i$, the transition uses only previously computed states.

For the optimized transition, before the query for state $i$, all values $v_1,\ldots,v_i$ have been computed from optimal previous states. The data structure must return the minimum over precisely the candidates with indices from $k_i$ to $i$.

In the segment tree, after construction and every completed update, each node stores the minimum of the elements in its range. A query combines only ranges entirely contained in the requested interval.

In the monotonic queue, after processing the current range, indices in the queue are increasing, their values are strictly increasing, and all retained indices belong to the current range. For every valid discarded candidate, there is a retained candidate with an index no smaller and a value no greater.

## Correctness justification

Every valid partition of a nonempty prefix has a last group $[j,i]$. The remaining part is a partition of the first $j-1$ elements and costs at least $dp[j-1]$. Conversely, appending a valid last group to an optimal partition of that smaller prefix produces a partition whose cost equals the corresponding transition. The minimum over all valid $j$ therefore equals the optimal cost. The initial state is correct, and the transition preserves the invariant, justifying the computation of all states in increasing index order.

The term $f(i)$ is identical for every valid $j$, so it can be moved outside the minimum. This transformation changes neither the set of transitions nor their costs. If the data structure returns the exact minimum over the specified range, the optimized transition produces the same value as exhaustive enumeration. With a nondecreasing left boundary, previously excluded indices never become valid again.

The invariant holds for a leaf by definition. An internal node's range is the union of its children's ranges, so the minimum of the children equals the minimum of the entire node. When one element changes, only its ancestors may become outdated; recomputing them from the bottom up restores the invariant. During a query, every element of the requested range belongs to exactly one selected segment, so the minimum of their values equals the minimum of the original range.

Suppose $p<j$ and $v_p\ge v_j$. After inserting $j$, any future range containing $p$ also contains $j$, because the right boundary never decreases and the left boundary moves right. Thus $p$ can never provide a better minimum and may be discarded. If its replacement is later removed from the back, it is replaced by an even later candidate with a value no greater. Removing indices from the front is safe because indices outside the left boundary never return. Therefore, the minimum among retained candidates equals the minimum among all valid candidates. Since values are increasing, this minimum is at the front of the queue.

## Complexity analysis

If checking validity and computing a group cost take $O(1)$ time, directly enumerating all starting indices requires up to $\sum_{i=1}^{n}i=n(n+1)/2$ transitions. The worst-case running time is $O(n^2)$, and the dynamic programming array requires $O(n)$ auxiliary space.

If $f$ and $g$ can be evaluated in $O(1)$ time, preparing candidates takes $O(n)$ time. Maintaining the nondecreasing boundary also takes $O(n)$ total time if validity can be checked in $O(1)$.

A balanced tree has height $O(\log n)$ and $O(n)$ nodes. An update follows one path to the root, and a query uses at most a constant number of selected nodes at each level. Both operations take $O(\log n)$ time. Construction takes $O(n)$ time and space. For $n$ dynamic programming states, one update and one query are performed per state, giving $O(n\log n)$ total time and $O(n)$ auxiliary space.

Each index is inserted once and removed at most once. Although a single insertion may trigger several removals, the total number of queue operations is $O(n)$. All transitions take $O(n)$ time and $O(n)$ auxiliary space in the worst case.

Direct enumeration takes $O(n^2)$ time. A segment tree reduces this to $O(n\log n)$, while a monotonic queue reduces it to $O(n)$ when the range boundaries are nondecreasing. If preliminary sorting takes $O(n\log n)$ time, both optimized implementations have an overall time complexity of $O(n\log n)$. Auxiliary space is $O(n)$ provided that sorting uses at most $O(n)$ auxiliary space.
