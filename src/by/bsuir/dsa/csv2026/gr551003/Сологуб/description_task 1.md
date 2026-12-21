## Текст задания (EN)

# Optimal Cache Misses Estimation

When migrating a caching proxy shard (such as a CDN node or an in-memory cache instance) to a new host, a cold-cache phase occurs: requests miss the cache and hit primary storage, increasing latency and database load. To benchmark the theoretical performance limit for a given cache size and separate eviction-policy inefficiencies from capacity limits, engineers analyze historical object access logs.

Consider a cache of capacity $K$ slots, initially empty. A sequence of $N$ requests for objects with identifiers $a_0, a_1, \dots, a_{N-1}$ arrives. Assume every object occupies exactly $1$ slot, and requests are processed strictly one by one in order.

When processing a request for object $x$:
- if $x$ is already in the cache, a **hit** occurs and the miss count stays unchanged;
- if $x$ is not in the cache, a **miss** occurs, the miss counter increases by $1$, object $x$ is loaded into the cache, and if $K$ objects were already in the cache prior to loading, one currently cached object must be **evicted** to free $1$ slot.

By Belady's algorithm, the minimum possible total number of cache misses is achieved by evicting, on every miss when the cache is full, the cached object whose next access occurs **furthest in the future** (or never occurs again in the remainder of the sequence).

Given the request sequence $a$ and cache capacity $K$, compute the minimum number of cache misses.

### Input Format

The first line contains two integers $N$ and $K$ — the number of requests and the cache capacity in slots.

The second line contains $N$ integers $a_0, a_1, \dots, a_{N-1}$ — the requested object identifiers.

### Output Format

Output a single integer — the minimum number of cache misses over the entire sequence.

### Constraints

- $1 \le N \le 2 \cdot 10^5$
- $1 \le K \le 2 \cdot 10^5$
- $-9223372036854775808 \le a_i \le 9223372036854775807$ (signed 64-bit integer)
- Time limit: $1.0$ s; memory limit: $256$ MB.

### Example Explanation

For `N = 6, K = 3` and sequence `[1, 2, 3, 1, 4, 2]`:
1. Request `1`: miss (`misses = 1`), cache `{1}`.
2. Request `2`: miss (`misses = 2`), cache `{1, 2}`.
3. Request `3`: miss (`misses = 3`), cache `{1, 2, 3}`.
4. Request `1`: hit (`misses = 3`).
5. Request `4`: miss (`misses = 4`), cache is full with `{1, 2, 3}`. `2` is requested again at index `5`, while `1` and `3` never appear again. Evict one of them (e.g., `1`) and insert `4`; cache becomes `{2, 3, 4}`.
6. Request `2`: hit (`misses = 4`).

Total misses: `4`.

---