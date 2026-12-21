## Brief theory

**LRU inclusion property.** At any moment, a pool of size $C$ contains exactly the $C$ most recently used distinct pages (or all pages seen so far, if there are fewer). This follows by induction over the accesses. Hence the contents of a pool of size $C$ are always contained in a pool of size $C+1$.

**Stack distance.** For a repeated access $i$ whose previous access to the same page was at $t$, let $d_i$ be the number of distinct pages in $[t, i-1]$, including that page itself. The access is a hit if and only if $d_i \le C$. A first access is always a miss. Therefore

$$H(C) = \#\{i : d_i \le C\}.$$

Computing every $d_i$ once gives the results for all pool sizes at the same time.

**Fenwick tree.** Keep an array indexed by trace position with a $1$ only at the *latest* access of each page. Then $d_i$ is the sum over $[t, i-1]$. Afterwards, move the one from position $t$ to position $i$. Store latest positions in a hash map, or compress page IDs by sorting.

**Answering queries.** Build a histogram of the values $d_i$ and its prefix sums $H(C)$. The function $H$ is non-decreasing. The required number of hits is

$$R = \left\lfloor \frac{p \cdot N + 9999}{10000} \right\rfloor.$$

The answer is the first $C$ with $H(C) \ge R$, found by binary search. If $R > H(N)$, the answer is `-1`. All arithmetic is integer, so there are no floating-point errors.

**Complexity.** $O((N + Q)\log N)$ time and $O(N + Q)$ memory. Naively simulating every size takes at least $O(N \cdot U)$, where $U$ is the number of distinct pages: up to $4 \cdot 10^{10}$ operations.
