## Model

Parent links form a forest: vertices are backups, roots are full backups.

## Key observation

Let $M_i$ be the latest creation time in the subtree of vertex $i$ (including $i$). Backup $i$ is required for threshold $T$ if and only if $M_i \ge T$: being required means the subtree contains a backup with time at least $T$. Hence exactly the backups with $M_i < T$ are deleted.

## Computing $M_i$

Initially $M_i = t_i$. Since $p_i < i$, all descendants have larger numbers. Iterate $i$ from $n$ down to $1$ and apply

$$M_{p_i} = \max(M_{p_i}, M_i), \quad p_i > 0.$$

When we reach $i$, all its descendants have been processed, so $M_i$ is final. No recursive DFS is needed, so a long chain cannot overflow the stack.

## Answering queries

Sort the pairs $(M_i, s_i)$ by $M_i$ and build prefix sums of sizes. Use binary search to find the number $k$ of backups with $M_i < T$. The answer is the sum of the first $k$ sizes.

## Complexity

Time $O((n + q) \log n)$, memory $O(n)$ (excluding the input). Checking every backup for every query costs $O(nq)$, up to $4 \cdot 10^{10}$ operations.