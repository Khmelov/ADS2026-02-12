# Minimum CDN Cache Capacity

## Task

An online store serves product thumbnails through a content delivery network (CDN). Several services share disk space on one CDN node. The store wants to reserve as little space as possible for thumbnails. The node may fetch files from the origin server at most $L$ times over the entire logged period.

Given a log of $N$ requests, find the smallest integer cache capacity $K$ in files that meets this limit. Testing every capacity by replaying the entire log for each one takes on the order of $N^2$ steps even if individual requests are fast.

## Cache model

All files have the same size. The cache starts empty. Requests are processed sequentially in arrival order. Files never change or expire, and there is no prefetching.

- On a **hit**, the node serves the cached file and updates its last access time.
- On a **miss**, the node contacts the origin exactly once. If $K>0$ and the cache is full, it evicts the least recently used file (LRU). It then stores the fetched file as the most recently used item.
- When $K=0$, caching is disabled. Every request is a miss and no files are stored.

The request index serves as the access time, so ties are impossible. Requesting an evicted file again causes another miss.

## Input

The first line contains two integers $N$ and $L$, the log length and the maximum number of origin requests over the entire log. The second line contains $N$ space-separated integer file IDs $a_1,\ldots,a_N$ in request order. Equal IDs refer to the same file.

## Constraints

- $1 \le N \le 200\,000$, $0 \le L \le N$.
- $1 \le a_i \le 10^9$. IDs may repeat.
- Time limit $5$ seconds, memory limit $256$ MiB.

## Output

Print one integer, the minimum possible $K$. Print $0$ if the limit is met with caching disabled. Print $-1$ if no capacity works.

## Example

**Input**

```text
6 4
1 2 1 3 1 2
```

**Output**

```text
2
```

For $K=2$, the cache evolves as shown below. The eviction candidate appears on the left and the most recently requested file on the right.

| Request | Cache after request | Result | Total misses |
|---:|:---|:---|---:|
| 1 | 1 | MISS | 1 |
| 2 | 1 2 | MISS | 2 |
| 1 | 2 1 | HIT | 2 |
| 3 | 1 3 | MISS | 3 |
| 1 | 3 1 | HIT | 3 |
| 2 | 1 2 | MISS | 4 |

The third request refreshes file $1$, so the node evicts file $2$ when it fetches file $3$. There are $4$ misses in total. Both $K=0$ and $K=1$ give $6$ misses because consecutive requests always differ. The minimum feasible capacity is $2$.