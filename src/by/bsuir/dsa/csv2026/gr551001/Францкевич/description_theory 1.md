# What do we need to know about a group of reports?

A developer links two failures. Do we have to read every report again to find the earliest failure? If we already know the earliest timestamp in each group, we only need to compare two numbers. Finding the combined size is just as easy. We add the two counts.

The remaining question is how to look up these values quickly using any report number. Suppose we store a group ID for each report and scan the entire array on every merge. With $N=Q=2\cdot10^5$, this can take about $4\cdot10^{10}$ checks.

## One representative per group

Groups only merge. A *disjoint set union* (DSU) structure supports exactly this pattern. Represent each group as a tree. Report $v$ points to its parent $parent[v]$. The root points to itself and represents the entire group.

The operation `find(v)` follows parent links to the root. On the way back, we redirect every visited node to the root. This is *path compression*. It preserves group membership and shortens future searches.

At root $r$, store the group size $size[r]$ and the earliest failure time $first[r]$. To answer `COUNT a` or `FIRST a`, find the root of report $a$ and read the corresponding value.

## When would adding the counts be wrong?

For `MERGE a b`, find the roots $x$ and $y$. If $x=y$, both reports already belong to the same group. Adding the counts would double its size, so we stop here.

Otherwise, label the roots so that $size[x]\ge size[y]$. Attach the smaller tree to the larger one and update the values at root $x$.

$$
\begin{aligned}
parent[y] &\gets x,\\
size[x] &\gets size[x]+size[y],\\
first[x] &\gets \min(first[x],first[y]).
\end{aligned}
$$

In the first example, just before `MERGE 3 4`, we have groups $\{1,3\}$ and $\{2,4\}$. Both have size $2$, and their earliest timestamps are $1700000000300$ and $1700000000100$. The merged group has $2+2=4$ reports and a minimum timestamp of $1700000000100$. Now `MERGE 2 1` refers to reports in the same group, even though this pair has never been merged directly. The size stays at $4$.

## Why does it work?

**Invariant.** After each command, reports in the same group share a root, and distinct groups have distinct roots. Each root stores the exact number of reports in its group and their minimum timestamp.

Initially, group $i$ contains one report with timestamp $t_i$. Path compression preserves the root. When two distinct roots are merged, the groups are disjoint, so their sizes add up and the earliest timestamp comes from one of the two groups. Other groups stay unchanged. A redundant merge does nothing. The invariant therefore holds after every command, and both queries return the correct values.

## Complexity

Whenever the smaller tree is attached, the group size at least doubles for each of its members. Even without path compression, the depth is therefore at most $\lfloor\log_2 N\rfloor$. Path compression speeds up searches further.

With both optimizations, the standard amortized bound per DSU operation is $O(\alpha(N))$, where $\alpha$ is the inverse Ackermann function. Initialization and all commands take $O(N+Q\alpha(N))$ time. The three arrays use $O(N)$ space, or $O(N+Q)$ including the output buffer. In Java, timestamps up to $10^{13}$ require `long`.