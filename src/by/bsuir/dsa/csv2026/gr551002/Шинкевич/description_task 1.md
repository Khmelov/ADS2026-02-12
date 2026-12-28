# Optimal Telemetry Stream Batching

## Context and Problem Statement

A telemetry ingestion service receives a stream of events from distributed agents. Each event carries a unique generation timestamp $a_i$ (in nanoseconds). Due to network jitter and varying routing latencies, events arrive into an ingestion buffer of size $N$ with local out-of-order anomalies.

Before flushing data to disk as immutable storage segments (L0 files), the buffer must be partitioned into exactly $K$ non-empty contiguous micro-batches to cap the number of files created per flush cycle and prevent background compaction degradation. Reordering events across different micro-batches is prohibited — cut boundaries split the original buffer into $K$ consecutive subarrays.

Each micro-batch is dispatched to its own worker thread and sorted in ascending order of timestamps $a_i$ using insertion sort prior to disk serialization. On nearly sorted data, the dominant CPU and cache cost comes from shifting elements in memory: swapping two adjacent elements inside a micro-batch takes $1$ unit of time. When the buffer size scales up to $N = 2000$, a naive search over all split points in $O(K \cdot N^2)$ time causes ingestion timeouts on the hot path, so the scheduler requires an algorithm running in at most $O(K \cdot N \log N)$ or $O(N^2)$ time.

Find a partition of the buffer of $N$ events into $K$ non-empty contiguous micro-batches that minimizes the total number of adjacent swaps required to sort every micro-batch.

### Formal Model and Assumptions

1. You are given an array of $N$ pairwise distinct integers $a_1, a_2, \dots, a_N$.
2. Partition the index set $\{1, 2, \dots, N\}$ into $K$ non-empty contiguous segments $[l_1, r_1], [l_2, r_2], \dots, [l_K, r_K]$ such that $l_1 = 1$, $r_K = N$, and $l_{m+1} = r_m + 1$ for all $1 \le m < K$.
3. The sorting cost of a segment $[l_m, r_m]$ is the minimum number of adjacent swaps needed to arrange subarray $a_{l_m \dots r_m}$ in strictly increasing order (which equals the number of inversions in that segment).
4. Overhead from buffer slicing and thread dispatching is assumed negligible compared to sorting cost.

## Input Format

The first line contains two integers $N$ and $K$ — the number of events in the ingestion buffer and the required number of micro-batches.

The second line contains $N$ integers $a_1, a_2, \dots, a_N$ — event timestamps in arrival order.

## Output Format

Print a single integer — the minimum total number of adjacent element swaps required to sort all $K$ micro-batches in ascending order.

## Constraints

* $1 \le K \le N \le 2000$
* $1 \le a_i \le 10^9$ for all $1 \le i \le N$
* All values $a_i$ are pairwise distinct ($a_i \ne a_j$ for $i \ne j$).
* The maximum possible answer does not exceed $\frac{N(N - 1)}{2} < 2 \cdot 10^6$ and fits in a signed 32-bit integer.

## Examples

### Example 1

**Input:**
```text
10 3
9 30 45 2 5 7 10 3 16 22
```

**Output:**
```text
0
```

**Explanation:**
The buffer can be split into three already sorted micro-batches: `[9, 30, 45]`, `[2, 5, 7, 10]`, and `[3, 16, 22]`. No adjacent swaps are required.

### Example 2

**Input:**
```text
7 3
7 6 5 4 3 2 1
```

**Output:**
```text
5
```

**Explanation:**
An optimal partition is `[7, 6, 5]`, `[4, 3]`, and `[2, 1]`. Sorting the first micro-batch takes $3$ swaps (`[7, 6, 5]` $\to$ `[6, 7, 5]` $\to$ `[6, 5, 7]` $\to$ `[5, 6, 7]`), the second takes $1$ swap, and the third takes $1$ swap, totaling $3 + 1 + 1 = 5$.

### Example 3

**Input:**
```text
5 2
1 4 2 5 3
```

**Output:**
```text
1
```

**Explanation:**
Splitting into `[1, 4]` and `[2, 5, 3]` requires $0$ swaps in the first micro-batch and $1$ swap (`5` and `3`) in the second.