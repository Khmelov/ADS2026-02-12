# Which package should be evicted?

Suppose the cache holds two equal-sized packages. After requests $1,2,1$, package $1$ was loaded first, but package $2$ has gone the longest without an access. A FIFO queue would evict package $1$. LRU (Least Recently Used) also accounts for repeated accesses.

## Access order

Keep a doubly linked list ordered from least to most recently used. Package IDs form a dense range, so arrays `prev` and `next` give direct access to both neighbors. Index $0$ is a sentinel. The first package is `next[0]` and the last is `prev[0]`. Both are zero for an empty list. A separate `present` array tracks membership.

- On a hit, detach the node and append it to the tail. The occupied space stays the same.
- On a miss, add the package size to the answer. If the size exceeds $C$, the request is complete.
- Otherwise, remove nodes from the head and subtract their sizes from the occupied space until the new package fits. Append it to the tail and account for its size.

## Correctness

After each request the list contains exactly one node per cached package, in increasing order of last access. The occupied byte count equals the sum of their sizes, and the answer equals the sum of package sizes over all misses, including repeated misses.

All three claims hold for an empty cache. On a hit, only the requested package changes its position relative to the others. A miss accounts for exactly one download. An oversized package leaves the list unchanged. Otherwise, each head removal evicts precisely the LRU package and preserves the relative order of the remaining nodes. The loop terminates because the new package fits at least in an empty cache. Appending it restores the invariant. A build boundary changes nothing, so the answer is correct after the last request.

## Complexity

Each list operation takes $O(1)$ time. A single request can trigger many evictions, but each eviction corresponds to a distinct earlier insertion. Over $RQ$ requests there are at most $RQ$ insertions and no more evictions than insertions. Total time is $O(N+RQ)$ and space is $O(N+Q)$ including the log of one build.

The answer is at most $3000 \cdot 100 \cdot 10^{12}=3 \cdot 10^{17}$ bytes and fits in a Java `long`.
