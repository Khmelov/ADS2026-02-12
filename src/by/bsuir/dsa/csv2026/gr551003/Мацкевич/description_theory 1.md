# Range Shard Rebalancing

## Key idea: binary search on the answer

Finding the optimal $M$ directly is hard. Checking whether a given threshold $M$ is achievable is easy. Define the predicate

$$P(M) = \bigl[\text{the sequence can be split into at most } K \text{ segments with sum} \le M\bigr].$$

**Monotonicity.** If $P(M)$ holds, then $P(M')$ holds for every $M' > M$: the same split works. Hence the answer is the smallest $M$ with $P(M) = \text{true}$, and it can be found by binary search on the range

$$\Bigl[\max_i w_i,\ \sum_i w_i\Bigr].$$

The lower bound holds because a shard is indivisible. The upper bound holds because a single segment containing every shard is always admissible.

**"At most $K$" equals "exactly $K$ non-empty".** Suppose a split into $t < K$ segments with sums $\le M$ exists and $K \le N$. Any segment of length $\ge 2$ can be cut: the parts' sums do not grow because $w_i \ge 0$. Repeating the cuts yields exactly $K$ non-empty segments.

## Checking $P(M)$ greedily

Scan from left to right and add a shard to the current segment while the sum stays $\le M$. Otherwise start a new segment. The resulting number of segments $g(M)$ is **minimal**.

**Proof (invariant).** Let greedy cover a prefix of length $p_j$ after $j$ segments, and let an arbitrary admissible split cover a prefix of length $q_j$. Induction shows $p_j \ge q_j$. If $p_{j-1} \ge q_{j-1}$, then the segment $(q_{j-1}, q_j]$ has sum $\le M$. Its subsegment $(p_{j-1}, q_j]$ also has sum $\le M$, and greedy takes the longest possible segment, so $p_j \ge q_j$. Therefore greedy never uses more segments than the optimum.

Thus $P(M) \iff g(M) \le K$.

## Recovering the lexicographically largest plan

With the optimal $M$ known, build segments from left to right. Node $j$ takes as many shards as possible while the sum stays $\le M$, but leaves at least one shard for each of the $K - j$ remaining nodes.

**Why this works.** Let $h(s)$ be the minimal number of segments for the suffix starting at position $s$. The function $h(s)$ is non-increasing in $s$: a suffix of a suffix splits no worse. So the longest admissible segment for node $j$ never makes the remainder harder to split. The remainder splits into $\le K - j$ segments with sums $\le M$, and the reserved length guarantees they can be made exactly $K - j$ non-empty ones. Every $c_j$ is chosen as large as possible such that a solution still exists. That is exactly the definition of the lexicographic maximum.

## Complexity

- One check of $P(M)$ takes $O(N)$.
- The number of binary search iterations is $O\bigl(\log \sum w_i\bigr) \le \lceil \log_2 (2 \cdot 10^{14}) \rceil = 48$.
- Plan recovery takes $O(N)$.

Time: $O(N \log S)$, where $S = \sum w_i$. That is about $10^7$ operations. Memory: $O(N)$.

For comparison, the direct DP $dp[j][i]$ ("minimal maximum for the first $i$ shards on $j$ nodes") runs in $O(K N^2)$ and is infeasible for $N = 2 \cdot 10^5$.

## Common mistakes

- A 32-bit type for sums: $S$ reaches $2 \cdot 10^{14}$.
- Lower search bound $0$ instead of $\max w_i$: for $M < w_i$ the greedy check is incorrect.
- Recovery without reserving one shard for each remaining node: some nodes end up empty (example 2).
