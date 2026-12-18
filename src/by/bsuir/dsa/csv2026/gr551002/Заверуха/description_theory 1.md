# Brief Theory

## Main Idea

This problem belongs to the Data Structures section and the Range Queries subsection.

Directly simulating an LRU cache for every capacity requires $O(NQ)$ time when using a data structure with average constant-time operations.

The solution can be optimized using a Fenwick tree, which supports point updates and range sum queries in $O(\log N)$ time.

## LRU Property

Consider a page request at position $i$.

Let $p$ be the position of the previous request for the same page, and let $d$ be the number of distinct pages requested between positions $p$ and $i$.

The page remains in a cache of capacity $C$ if and only if

$$
d < C.
$$

Therefore, the minimum cache capacity required for this request to be a hit is

$$
C_{\min}=d+1.
$$

If the page is requested for the first time, the request always results in a cache miss.

## Using a Fenwick Tree

Process all requests sequentially.

For each page, store its most recent occurrence in a TreeMap.

Create an array $B$ whose values are maintained using a Fenwick tree.

The following invariant is maintained:

- $B[k]=1$ if position $k$ is the most recent occurrence of a page among all processed requests.
- $B[k]=0$ otherwise.

Therefore, every previously requested page corresponds to exactly one active position.

Define the prefix sum as

$$
S(x)=\sum_{k=1}^{x}B[k].
$$

If the page previously appeared at position $p$, the number of distinct pages between the two requests can be calculated using a range sum query over $[p+1,i-1]$.

$$
d=S(i-1)-S(p).
$$

If the two requests are consecutive, the corresponding range is empty and $d=0$.

After calculating this value, remove the mark from the previous position and add a mark at the current position.

$$
B[p]=0,\qquad B[i]=1.
$$

If the page appears for the first time, only the current position is marked.

## Query Preprocessing

Create an array $H$, where $H[k]$ stores the number of requests whose minimum required cache capacity is $k$.

For every repeated request, perform the following operation:

$$
H[d+1] \leftarrow H[d+1]+1.
$$

After processing all page requests, compute the prefix sums of $H$.

$$
P(c)=\sum_{k=1}^{c}H[k].
$$

Let $P(0)=0$.

The value $P(c)$ represents the number of cache hits for capacity $c$.

The number of cache misses is calculated as

$$
M(C)=N-P(\min(C,N)).
$$

## Correctness Proof

The LRU replacement policy keeps the $C$ most recently accessed distinct pages in the cache, ordered by their last access time.

After a page is accessed, each distinct other page requested for the first time since that access increases the number of pages used more recently.

Repeated requests for already counted pages do not increase this number.

Therefore, if $d$ distinct pages have been accessed since the previous request, the requested page occupies position $d+1$ in descending order of last access time.

The Fenwick tree calculates $d$ correctly because only the latest occurrence of each page is marked.

Prefix sums count every cache hit for all capacities that are sufficient for that hit.

Consequently, the calculated number of cache misses is correct for every query.

## Complexity Analysis

- Processing one page request — $O(\log(N+2))$.
- Processing all page requests — $O(N\log(N+2))$.
- Computing prefix sums — $O(N)$.
- Answering one query — $O(1)$.

Total time complexity:

$$
O(N\log(N+2)+Q).
$$

Auxiliary space complexity:

$$
O(N+1).
$$