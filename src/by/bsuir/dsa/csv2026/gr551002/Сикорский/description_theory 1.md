# Brief Theory

## Reduction to the Minimum Subarray Sum

For any $0\le i\le j\le m$:
$$
S_i-S_j=-\sum_{t=i+1}^{j} a_{l+t-1}.
$$
For $i=j$ the sum is empty and equals 0. Hence
$$
D(l,r)=\max_{0\le i\le j\le m}(S_i-S_j)
=-\min_{0\le i\le j\le m}\sum_{t=i+1}^{j}a_{l+t-1}
=-\min\left(0,\ \min_{l\le p\le q\le r}\sum_{t=p}^{q}a_t\right).
$$
In other words, the maximum drawdown is minus the minimum subarray sum, where the empty subarray is allowed. Denote this value by $\mathrm{minSub}(l,r)$; then $D(l,r)=-\mathrm{minSub}(l,r)$.

## Segment Aggregate and Merge

For every segment store the quadruple
$$
(\mathrm{sum},\mathrm{minPref},\mathrm{minSuff},\mathrm{minSub}),
$$
where
$$
\begin{aligned}
\mathrm{sum}&=\sum_{t=l}^{r}a_t,\\
\mathrm{minPref}&=\min_{0\le k\le r-l+1}\sum_{t=l}^{l+k-1}a_t,\\
\mathrm{minSuff}&=\min_{0\le k\le r-l+1}\sum_{t=r-k+1}^{r}a_t,\\
\mathrm{minSub}&=\min\left(0,\ \min_{l\le p\le q\le r}\sum_{t=p}^{q}a_t\right),
\end{aligned}
$$
and all minima allow the empty segment (whose sum is 0). Therefore $\mathrm{minPref}\le 0$, $\mathrm{minSuff}\le 0$, $\mathrm{minSub}\le 0$.

Let a segment be split into a left part $L$ and a right part $R$. Any subarray lies entirely in $L$, entirely in $R$, or crosses the boundary. In the latter case it is a suffix of $L$ followed by a prefix of $R$. Hence:
$$
\begin{aligned}
\mathrm{sum}&=\mathrm{sum}_L+\mathrm{sum}_R,\\
\mathrm{minPref}&=\min(\mathrm{minPref}_L,\ \mathrm{sum}_L+\mathrm{minPref}_R),\\
\mathrm{minSuff}&=\min(\mathrm{minSuff}_R,\ \mathrm{sum}_R+\mathrm{minSuff}_L),\\
\mathrm{minSub}&=\min(\mathrm{minSub}_L,\ \mathrm{minSub}_R,\ \mathrm{minSuff}_L+\mathrm{minPref}_R).
\end{aligned}
$$

The neutral element is (0, 0, 0, 0), corresponding to the empty segment. The merge is associative, so it can be stored in a segment tree.

## Correctness

For $i\le j$, the difference $S_i-S_j$ equals the sum $a_{i+1}+\dots+a_j$ with the opposite sign. For $i=j$ the empty sum is 0, so maximizing over $i\le j$ is the same as taking minus the minimum over all (including empty) subarrays. This gives $D(l,r)=-\mathrm{minSub}(l,r)$.

The merge formulas follow by case analysis. A prefix of the union either lies entirely in $L$ or contains all of $L$ and a prefix of $R$. The suffix case is analogous. A subarray either lies in $L$, lies in $R$, or crosses the boundary; in the latter case it is a suffix of $L$ plus a prefix of $R$, and the minimum is attained independently by the minimum suffix and the minimum prefix.

It remains to apply induction on the tree: a leaf stores the aggregate of one element, and an internal vertex stores the merge of its children, which is the aggregate of its segment. A query merges the aggregates of disjoint pieces from left to right; associativity makes this correct. The answer is minus $\mathrm{minSub}$.

## Complexity

- Building: $O(N)$.
- Point assignment: $O(\log N)$.
- Range query: $O(\log N)$.
- Total: $O(N+Q\log N)$ time and $O(N)$ memory.

For N = Q = 2·10^5 this is about 7·10^6 merges. Recomputing every query naively takes O(NQ), about 4·10^10 actions.

## Implementation Notes

- Sums can reach 2·10^14 in absolute value, so a 64-bit type is needed.
- Order matters in a query: $\mathrm{minPref}$ and $\mathrm{minSuff}$ are not symmetric, so the left and right parts cannot be swapped.
- An iterative tree with neutral padding leaves (0, 0, 0, 0) is convenient.
- For a single element $x$, the aggregate is $(x,\min(0,x),\min(0,x),\min(0,x))$.
