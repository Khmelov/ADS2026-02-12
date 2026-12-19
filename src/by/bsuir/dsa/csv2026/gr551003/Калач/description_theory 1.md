# Theory: Stack Distance and the Fenwick Tree

**Inclusion property.** At any moment an LRU cache of capacity $C$ holds the $C$ most recently used distinct keys (or all of them if there are fewer). So its contents are a subset of those of a cache of capacity $C+1$, and $H(C)$ is non-decreasing.

**Stack distance.** Suppose a key is requested at position $i$ and was previously requested at position $t$. Let $d$ be the number of distinct keys in $[t, i)$, including the key itself. Request $i$ is a hit if and only if $d \le C$. The first access to a key is always a miss. Therefore

$$H(C) = \sum_{d=1}^{C} cnt[d],$$

where $cnt[d]$ is the number of repeated requests with distance $d$. A single pass over the log answers all capacities at once.

**Computing $d$ quickly.** Keep an array over log positions: $1$ if the position is the *latest so far* access to its key, otherwise $0$. Then $d$ is the number of ones from position $t$ onwards. Before processing request $i$:

1. $d = U - S(t-1)$, where $U$ is the number of keys seen so far and $S$ is a prefix sum;
2. increment $cnt[d]$ and clear position $t$;
3. set position $i$ to one.

A Fenwick tree performs prefix sums and point updates in $O(\log N)$. A hash map stores $t$ for every key.

**Answering questions.** The required number of hits is $need = \lceil pN / 10^6 \rceil$ (computed in 64-bit). $H$ is non-decreasing, so the minimum $C$ with $H(C) \ge need$ is found by binary search. If $H(N) < need$, the answer is $-1$.

**Complexity.** $O((N+Q)\log N)$ time (expected for hash map operations; key length is bounded), $O(N)$ memory.

**Why not something simpler.** Simulating every capacity costs $O(NU)$. Binary search on the capacity with simulation is fine for one question, but with $Q$ questions it costs up to $O(QN\log N)$.