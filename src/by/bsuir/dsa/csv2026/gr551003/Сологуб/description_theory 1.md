Suppose we have a sequence of $N$ requests and a cache of capacity $K$ slots. Whenever a miss happens and the cache is full, we must choose which of the $K$ stored items to evict.

**Belady's Theorem (MIN algorithm):** the minimum possible number of misses is achieved by evicting the cached item whose next access occurs **furthest in the future** (or never occurs again).

## Idea and Preprocessing

Scanning the remaining requests on every miss in $O(K \cdot (N - i))$ takes up to $O(N^2)$ time in the worst case, which leads to `TL` when $N, K \le 2 \cdot 10^5$.

For every index $i \in [0, N - 1]$, we precompute `next_use[i]` — the smallest index $j > i$ with the same identifier $a_j = a_i$, or a sentinel $\infty$ (such as $N$) if the item does not appear again. A single right-to-left pass with a map of last seen positions computes all values.

## Maintaining the Cache

At any moment, the cache holds at most $K$ distinct keys. We maintain:
- a map `cached_next` storing the current `next_use` value for each cached key;
- an ordered set `future_order` of pairs `(next_use, key)` to find the item with the furthest next access in logarithmic time.

When processing request $x$ at index $i$ with `nxt = next_use[i]`:
- **hit:** update `next_use` for $x$ from its old value to `nxt` and move its pair in `future_order`;
- **miss:** increment the miss counter by $1$. If the cache already has $K$ items, pop the maximum element from `future_order` (the last element in the set), erase it from both structures, and insert $x$ with `nxt`.

## Why It Works and Complexity

Keeping an item that will be needed later rather than one needed sooner preserves slots for imminent requests and avoids extra misses.

Time complexity is $O(N \log U)$ (or $O(N \log \min(N, K))$), where $U \le N$ is the number of distinct keys; space complexity is $O(N)$ for `next_use` and the cache structures.