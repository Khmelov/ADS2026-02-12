# Sizing a Buffer Pool from an Access Trace

## Context

A database keeps frequently used table and index pages in RAM, in a **buffer pool**. A pool that is too small causes constant disk reads, while a pool that is too large wastes expensive memory.

Before changing the configuration, an engineer recorded a trace on a production server: the sequence of page IDs in the order they were accessed. Now, for several SLA options ("at least $p\%$ of accesses must be served from memory"), we need the smallest pool size that would have achieved the required hit ratio on this trace.

Running a separate cache simulation for every size is too slow: the trace is long, and there are many possible sizes and queries.

## Cache model

The pool holds at most $C \ge 0$ pages of equal size and is **empty** at the start of the trace. On an access to page $x$:

- if $x$ is in the pool, it is a **hit**; $x$ becomes the most recently used page;
- otherwise it is a **miss**; $x$ is loaded into the pool, and if the pool already contains $C$ pages, the least recently used one is evicted first (LRU policy).

If $C = 0$, no pages are stored and every access is a miss.

We assume there is no prefetching, page pinning or page deletion, and reads are not distinguished from writes. The first access to a page is always a miss and counts towards the total number of accesses.

## Task

Let $H(C)$ be the number of hits over the whole trace with pool size $C$. For each query $p_j$, find the smallest integer $C \ge 0$ such that

$$10000 \cdot H(C) \ge p_j \cdot N.$$

The value $p_j$ is given in hundredths of a percent: $9950$ means $99.50\%$. If no such $C$ exists, print `-1`.

## Input format

- The first line contains two integers $N$ and $Q$: the trace length and the number of queries.
- The second line contains $N$ integers $x_1, x_2, \ldots, x_N$: page IDs in access order.
- The third line contains $Q$ integers $p_1, p_2, \ldots, p_Q$.

## Output format

Print $Q$ lines. Line $j$ must contain the minimum pool size for query $p_j$, or `-1`. Answers are printed in query order.

## Constraints

- $1 \le N \le 2 \cdot 10^5$
- $1 \le Q \le 2 \cdot 10^5$
- $0 \le x_i \le 10^{18}$
- $0 \le p_j \le 10000$

Page IDs may repeat and need not be consecutive. Queries may repeat and are not sorted.

## Example

**Input**

```
10 5
1 2 3 1 2 4 1 2 3 4
4000 6000 6001 0 1
```

**Output**

```
3
4
-1
0
3
```

## Explanation

| $C$ | $0$ | $1$ | $2$ | $3$ | $\ge 4$ |
|---|---|---|---|---|---|
| $H(C)$ | $0$ | $0$ | $0$ | $4$ | $6$ |

- $p = 4000$: $4$ hits are needed, and $C = 3$ is enough.
- $p = 6000$: $6$ hits are needed, which requires $C = 4$.
- $p = 6001$: $\lceil 6.001 \rceil = 7$ hits are needed. There are $4$ distinct pages and their first accesses are misses, so there can be at most $6$ hits.
- $p = 0$: no hits are needed, so $C = 0$.
- $p = 1$: at least one hit is needed, and the first $C$ with $H(C) > 0$ is $3$.
