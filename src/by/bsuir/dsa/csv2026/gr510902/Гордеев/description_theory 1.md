## Two endpoints per block

Let $a_i$ and $b_i$ be the smallest and largest IDs of snapshots referencing block $i$. Both endpoints must be deleted to reclaim the block. This is also sufficient because the plan deletes every snapshot between them. Gaps and repeated references do not affect the result.

$$
\text{Block reclaimed} \iff L \le a_i \quad \text{and} \quad b_i \le R.
$$

## Answering queries in batches

Even with just two endpoints per block, a direct scan can take up to $4 \cdot 10^{10}$ checks. We can use the fact that all queries are known in advance.

1. Group blocks by $a_i$ and queries by $L$. Keep the original index of each query.
2. Sweep $L$ from $N$ down to $1$. First, for each block with $a_i=L$, add $s_i$ at position $b_i$ in a Fenwick tree.
3. For each query with the current $L$, take the prefix sum over $[1,R]$. Store the result at the original query index.

**Invariant.** Just before answering queries for $L$, the tree accounts for exactly the blocks with $a_i \ge L$. At $L=N$, these are the blocks in the first group processed. As $L$ decreases, all previously added blocks remain eligible and the new group is added before answering queries. The prefix ending at $R$ selects exactly those eligible blocks with $b_i \le R$. Each block was added once, so the sum is exact.

**Complexity.** A Fenwick tree supports point increments and prefix sums in $O(\log(N+1))$ time. Using arrays of lists for grouping gives $O(N+K+(M+Q)\log(N+1))$ time and $O(N+M+Q)$ space. Read each block's snapshot IDs one at a time, keeping only the two endpoints.