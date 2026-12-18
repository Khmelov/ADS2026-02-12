## When Is a Block Reclaimed?

At first glance, we could iterate over all blocks for each query and check whether any references remain. However, with $B = Q = 2 \cdot 10^5$, even a single check per block per query would require $4 \cdot 10^{10}$ operations.

We can take advantage of the fact that the backups being deleted form a contiguous range.

Suppose a block appears in backups $2$, $5$, and $8$. To reclaim this block, we must delete at least all backups from the second through the eighth. The number of occurrences between them does not matter.

For each block $j$, it is sufficient to store two values:

* $f_j$ — the index of the first backup containing the block;
* $t_j$ — the index of the last backup containing the block.

A block is reclaimed when deleting the range $[L,R]$ if and only if

$$
L \le f_j \le t_j \le R.
$$

If either the first or the last reference lies outside the deleted range, the block will continue to occupy disk space.

## Processing Queries

All queries are known in advance and are independent of one another. This allows us to use *offline query processing*, which means changing the order in which queries are processed while preserving the original order of the answers.

Group blocks by their last occurrence $t_j$ and queries by their right endpoint $R$.

Sweep the right endpoint $r$ from $1$ to $N$. At each step, perform two operations:

1. For every block with $t_j = r$, add its size $s_j$ to the value at position $f_j$.
2. Answer all queries whose right endpoint is $R = r$.

A Fenwick tree can perform these operations efficiently.

## Fenwick Tree

A Fenwick tree is a data structure that supports point updates and prefix sum queries in $O(\log N)$ time.

Let $P(x)$ denote the sum of the elements from position $1$ through position $x$. The sum over any range $[L,R]$ can be obtained using two prefix sum queries:

$$
S(L,R) = P(R) - P(L-1).
$$

This sum is the answer to the query.

## Why Does It Work?

By the time we process the right endpoint $R$, the tree contains the contributions of all blocks satisfying $t_j \le R$. Each block is added exactly once, regardless of the number of references to it.

Subtracting $P(L-1)$ excludes all blocks whose first occurrence is before $L$.

Consequently, only blocks whose references lie entirely within the deleted range contribute to the result. The sum of their sizes equals the amount of reclaimed disk space.

## Complexity Analysis

Let $M$ denote the total number of block references.

* Reading the backups and finding the first and last occurrences takes $O(N+M)$ time.
* Grouping blocks and queries takes $O(N+B+Q)$ time.
* Each block is added to the tree exactly once.
* Each query requires two prefix sum calculations.

The overall time complexity is

$$
O(N+M+(B+Q)\log(N+1)).
$$

The additional space complexity is

$$
O(N+B+Q).
$$

The maximum answer can reach $2 \cdot 10^{14}$ bytes, so 64-bit integers are required to store the sums.