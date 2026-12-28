# Brief theory

## Monotonicity and search bounds

Let $S=\sum_{i=1}^{N}a_i$ and $A=\max_i a_i$. The answer lies in $[A,S]$: no volume can be smaller than the largest block, and a limit of $S$ always suffices for a single volume. Let $F(C)$ mean that the blocks can be stored in at most $K$ volumes with limit $C$. If $F(C)$ is true, then $F(C')$ is true for every $C'\ge C$: the same partition remains feasible. Thus, we seek the first true value of a monotone predicate.

## Greedy feasibility check

For a fixed $C\ge A$, add blocks to the current volume in order while the next block fits. Otherwise, open a new volume. The check can return false as soon as the number of volumes exceeds $K$.

We prove that the greedy algorithm uses the minimum number of volumes. Let $g_j$ be the number of blocks stored by the greedy algorithm after $j$ volumes (set $g_j=N$ after completion), and let $p_j$ be the corresponding boundary of an arbitrary feasible partition. The invariant is $g_j\ge p_j$ for every $j$ in that partition.

For $j=0$, both boundaries are zero. Suppose $g_{j-1}\ge p_{j-1}$. If $g_{j-1}\ge p_j$, the claim already holds. Otherwise, blocks $g_{j-1}+1$ through $p_j$ form a suffix of the $j$-th group of the arbitrary partition, so their total size does not exceed $C$. The greedy algorithm takes the longest feasible prefix of the remaining blocks and reaches at least $p_j$. Hence, $g_j\ge p_j$. By induction, if an arbitrary partition finishes in $q$ volumes, the greedy algorithm finishes no later than its $q$-th volume. Since it constructs a feasible partition itself, its number of volumes is minimal.

## Binary search

Maintain the invariant that the minimum feasible limit lies in $[l,r]$. Initially, $l=A$ and $r=S$. While $l<r$, compute $m=l+\lfloor(r-l)/2\rfloor$. If $F(m)$ is true, set $r=m$; otherwise, set $l=m+1$. Monotonicity guarantees that the invariant is preserved. The interval strictly shrinks, and when $l=r$, it contains exactly one value — the answer.

## Complexity

One feasibility check requires $O(N)$ time and $O(1)$ auxiliary space. Binary search performs at most $\lceil\log_2(S-A+1)\rceil$ checks. Including input reading, the running time is $O(N(1+\log(S-A+1)))$, in particular $O(N\log(S+1))$. Under the given constraints, there are at most 51 checks. Space usage is $O(N)$ for storing blocks and $O(1)$ auxiliary space. All sums and search bounds are stored in 64-bit integers.
