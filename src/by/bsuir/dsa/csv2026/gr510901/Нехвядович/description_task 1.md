# Cache Miss and Eviction Counting in an LRU Cache

A reverse proxy keeps backend responses in memory: the cache holds at most $K$ entries, each identified by an object ID. Before changing the cache size, engineers replay a request log against a model of the cache. The number of misses shows how many requests will reach the backend, and the number of evictions shows how often the cache has to free up space.

The log contains up to $2 \cdot 10^5$ requests, and the cache capacity can be of the same order. A model that scans the whole cache on every request performs $O(N \cdot K)$ operations and exceeds the time limit.

## Problem

The cache is initially empty. Requests with keys $x_1, x_2, \dots, x_N$ arrive one after another. The cache uses the LRU (Least Recently Used) policy. When key $x_i$ is processed, one of two things happens:

- **Hit:** key $x_i$ is already in the cache. The counters do not change, and $x_i$ becomes the most recently used key.
- **Miss:** key $x_i$ is not in the cache. The number of misses increases by $1$. If the cache already holds exactly $K$ keys, the least recently used one is removed, and the number of evictions increases by $1$. Then $x_i$ is added to the cache as the most recently used key.

Find the number of misses and the number of evictions after the whole log has been processed.

Assume that requests are processed strictly one at a time in arrival order, every entry takes one slot, and entries have no time to live (TTL).

## Input Format

The first line contains two integers $N$ and $K$: the number of requests and the cache capacity.

The second line contains $N$ space-separated integers $x_1, x_2, \dots, x_N$.

## Output Format

Print two integers separated by a single space: the number of misses and the number of evictions.

## Constraints

- $1 \le N \le 2 \cdot 10^5$
- $1 \le K \le 2 \cdot 10^5$ ($K > N$ is possible)
- $1 \le x_i \le 10^{18}$, keys may repeat (use a 64-bit type)

## Example

Input:

```text
6 2
10 20 10 30 40 30
```

Output:

```text
4 2
```

## Explanation

Keys in the cache are listed from the least to the most recently used:

1. Request `10`: miss, cache `[10]`.
2. Request `20`: miss, cache `[10, 20]`.
3. Request `10`: hit, cache `[20, 10]`.
4. Request `30`: miss, `20` is evicted, cache `[10, 30]`.
5. Request `40`: miss, `10` is evicted, cache `[30, 40]`.
6. Request `30`: hit, cache `[40, 30]`.

The total is $4$ misses and $2$ evictions.
