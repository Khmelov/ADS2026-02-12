# Sizing an LRU Cache from a Request Log

## Context

Your service is getting an in-memory **LRU** (Least Recently Used) cache in front of its database. Memory costs money, so the cache should be as small as possible without breaking the SLA: the share of requests served from the cache (the *hit ratio*) must not fall below a given value.

You have a log of $N$ key accesses. Different teams ask for different hit ratios, so you must answer $Q$ questions at once: **what is the smallest cache capacity that would have been enough on this log?**

Re-simulating the cache for every possible capacity is too slow on large logs.

## Problem

The cache holds at most $C \ge 0$ keys and is initially empty. Requests are processed strictly in log order. For a request for key $k$:

- if $k$ is in the cache, it is a **hit**; $k$ becomes the most recently used key;
- otherwise it is a **miss**; if $C > 0$, key $k$ is inserted, and if the cache then holds $C+1$ keys, the least recently used one is evicted.

When $C = 0$, every request is a miss.

Let $H(C)$ be the number of hits with capacity $C$. For each value $p$, find the minimum integer $C \ge 0$ such that

$$H(C) \cdot 10^6 \ge p \cdot N .$$

Here $p$ is the required hit ratio in parts per million: $p = 950000$ means $95\%$. If no capacity satisfies the condition, the answer is $-1$.

**Assumptions:** every object occupies one cache slot; there is no TTL, invalidation or write operation; every request in the log is counted, including the unavoidable first misses.

## Input

- The first line contains two integers $N$ and $Q$.
- Each of the next $N$ lines contains one key, in request order.
- Each of the next $Q$ lines contains one integer $p$.

## Output

Print $Q$ lines: line $j$ contains the answer to question $j$.

## Constraints

- $1 \le N \le 2 \cdot 10^5$
- $1 \le Q \le 2 \cdot 10^5$
- $0 \le p \le 10^6$
- A key is a string of length $1$ to $20$ consisting of `a-z`, `0-9`, `/`, `_`, `.`, `-`. Keys are equal only if they match exactly.
- The product $p \cdot N$ can reach $2 \cdot 10^{11}$ and does not fit into a 32-bit integer.

## Example

Input:

```
8 5
a
b
a
c
b
a
d
a
0
250000
250001
500000
500001
```

Output:

```
0
2
3
3
-1
```

## Explanation

$H(0)=H(1)=0$, $H(2)=2$, and $H(C)=4$ for $C \ge 3$. For $p=250000$ at least $2$ hits are needed, while $p=250001$ already requires $3$. For $p=500001$ we need $5$ hits, but the log has $8$ requests and $4$ distinct keys, so there can be at most $4$ hits.