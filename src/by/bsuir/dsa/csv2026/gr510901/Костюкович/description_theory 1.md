# Minimum CDN Cache Capacity

## Testing one capacity

Let $M(K)$ be the miss count for capacity $K$. Each simulation starts with an empty cache. For $K=0$, return $N$ immediately.

For $K>0$, use an access-ordered `LinkedHashMap`. Its first key is the least recently used file and its last key is the most recently used one. Every value is `Boolean.TRUE`. A successful `get` moves the key to the end, while `null` indicates a miss. On a miss, increment the counter, evict the first key if full and append the new key.

## Why binary search works

Imagine a list of all files requested so far, ordered from most to least recently used. The LRU invariant states that after any prefix of the log, the cache contains the first $K$ files on this list, or the whole list if shorter. The map stores them in reverse order.

Initially the list is empty. Each request moves its file to the front of the imaginary list. On a hit, only the order changes. On a miss, the requested file enters the first $K$ positions and, if the cache is full, the previous $K$-th file falls outside them. LRU evicts precisely that file. This preserves the invariant.

Before every request, the larger cache therefore contains every file in the smaller cache. Each hit at capacity $K$ remains a hit at $K+1$, so $M(K+1)\le M(K)$.

## Finding the minimum

The range $[0,N]$ suffices. With $K=N$, each distinct file is fetched exactly once, which is the smallest possible number of origin requests.

The `minimumCapacity` method keeps the best feasible answer found so far and the interval that could still contain a smaller feasible capacity. If $M(mid)\le L$, record $mid$ and search to the left. Otherwise, all capacities up to and including $mid$ fail, so search to the right. When the interval is empty, the recorded value is the minimum, or the initial $-1$ if no solution exists.

## Complexity

One simulation takes expected $O(N)$ time with expected amortized $O(1)$ hash table operations. There are $O(\log(N+1))$ simulations. Total expected time is $O(N\log(N+1))$, with $O(N)$ space for the log and current cache. The result and all counters fit in a Java `int`.