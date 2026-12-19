# Page Misses in an LRU Cache

## Problem Statement

A search service reads its on-disk index in fixed-size pages. The development team needs to determine how much RAM should be allocated to the page cache on each server.

To compare different configurations before deployment, the developers recorded one hour of page requests.

For each of $Q$ proposed cache capacities, determine how many disk reads are required to process the same trace of $N$ page requests.

Simulating each configuration independently could require processing up to $4 \cdot 10^{10}$ requests, which significantly exceeds the available execution time.

## Cache Behavior

The cache uses the LRU (Least Recently Used) replacement policy.

Each configuration starts with an empty cache that can store at most $C$ pages.

Requests are processed sequentially in their original order.

- If the requested page is already in the cache, a cache hit occurs. The page becomes the most recently used page.
- If the requested page is absent, a cache miss occurs and exactly one disk read is performed.
- On a miss with $C>0$, the requested page is inserted into the cache and becomes the most recently used page.
- If the cache is full before insertion, the page whose last access occurred earliest is evicted.
- If $C=0$, every request results in a cache miss.

Pages with identical identifiers refer to the same page.

Assume that the data on disk remains unchanged, prefetching is disabled, and no additional caching layers are used.

## Input Format

The first line contains two integers $N$ and $Q$ — the number of page requests and the number of cache configurations, respectively.

The second line contains $N$ integers $a_1,a_2,\ldots,a_N$ — page identifiers in request order.

If $N=0$, the second line is empty.

Each of the following $Q$ lines contains one integer $C_j$ — the cache capacity measured in pages.

Capacities may repeat and appear in any order.

## Output Format

Print $Q$ lines.

On line $j$, print one integer representing the number of cache misses for capacity $C_j$.

Answers must be printed in the original query order, including repeated queries.

If the request trace is empty, output $0$ for every configuration.

## Constraints

- $0 \leq N \leq 2 \cdot 10^5$
- $1 \leq Q \leq 2 \cdot 10^5$
- $0 \leq a_i \leq 10^{18}$
- $0 \leq C_j \leq 10^9$

A 64-bit integer type is required to store page identifiers.

Time limit — $3$ seconds.

Memory limit — $256$ MiB.

## Example

### Input

8 5
4 7 4 9 7 7 4 9
2
0
3
1
2


### Output

6
8
3
7
6


## Example Explanation

Consider a cache with capacity $C=2$.

Pages in the table are listed from the most recently used to the least recently used.

| Step | Page | Cache contents | Result |
|---|---|---|---|
| 1 | 4 | 4 | Miss |
| 2 | 7 | 7, 4 | Miss |
| 3 | 4 | 4, 7 | Hit |
| 4 | 9 | 9, 4 | Miss |
| 5 | 7 | 7, 9 | Miss |
| 6 | 7 | 7, 9 | Hit |
| 7 | 4 | 4, 7 | Miss |
| 8 | 9 | 9, 4 | Miss |

The total number of cache misses is $6$.

For $C=0$, all $8$ requests result in cache misses.

For $C=3$, all three distinct pages fit into the cache, resulting in only $3$ misses.

For $C=1$, the only hit occurs when page $7$ is requested again at step six. The number of misses is $7$.

The repeated query with capacity $C=2$ produces the same result of $6$ misses.