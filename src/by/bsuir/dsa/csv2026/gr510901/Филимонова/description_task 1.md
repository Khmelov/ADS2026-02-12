# LRU Cache Simulation on a Request Log

A service returns user profiles and keeps a cache for $C$ records in front of the database. When there is no room, the cache evicts the record that has not been accessed for the longest time (the LRU strategy, least recently used). If a profile changes, its record is removed from the cache.

To choose the cache size, the team replays yesterday's request log through a model of the cache and counts hits, misses and evictions. The first version of the model kept the keys in a list and scanned it on every request: for $n = 2 \cdot 10^5$ and $C = 10^5$ this is on the order of $10^{10}$ comparisons. A model is needed where the time of one operation does not depend on $C$.

## Statement

The cache is a set of at most $C$ keys, initially empty. The operations are executed in the input order:

- `GET k` - a request for key $k$. If $k$ is in the cache, this is a **hit**. Otherwise this is a **miss**: if the cache already holds $C$ keys, the key whose last `GET` operation was the earliest is removed from it (an **eviction**), then $k$ is added to the cache. There is always exactly one such key.
- `DEL k` - if $k$ is in the cache, it is removed, otherwise nothing happens. `DEL` is not counted as a hit, a miss or an eviction.

Find the number of hits $H$, misses $M$ and evictions $E$.

## Input format

The first line contains two space-separated integers $n$ and $C$: the number of operations and the capacity of the cache. Each of the next $n$ lines contains one operation: `GET k` or `DEL k`, where $k$ is an integer without leading zeros, separated from the word by one space.

## Output format

Three integers, each on a separate line: $H$, $M$ and $E$.

## Constraints

- $1 \le n \le 2 \cdot 10^5$, $1 \le C \le 2 \cdot 10^5$;
- $1 \le k \le 10^{18}$ (a key does not fit into a 32-bit type);
- time limit - 2 seconds, memory limit - 256 MB.

We assume that all records have the same size, do not expire on their own, the operations are executed sequentially, and the input is valid.

## Example

Input:

```
9 2
GET 10
GET 20
GET 10
GET 30
GET 10
GET 20
DEL 10
GET 40
GET 10
```

Output:

```
2
6
3
```

The hits are operations 3 and 5. Operation 4 evicts key 20, not key 10: key 10 was accessed later. Operation 6 evicts key 30. After `DEL 10` only key 20 remains in the cache, so `GET 40` needs no eviction, and the last `GET 10` evicts key 20.