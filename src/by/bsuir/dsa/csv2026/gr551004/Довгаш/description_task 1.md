# Distributing a Log Among Indexing Workers

## Background

An audit-log search service builds an index from event records. The log is a sequence of $N$ records in arrival order; the size of the $i$-th record is $a_i$ bytes. Indexing is performed by workers running in parallel.

Record order matters: a later record may override an earlier one. Therefore every worker receives a **contiguous range** of records, and the resulting partial indexes are simply concatenated in range order, with no re-sorting. Records cannot be reordered and cannot be split between workers.

A worker's running time is proportional to the total size of its records in bytes. A batch is finished when the last worker finishes, so the batch time is determined by the most loaded worker. In addition, a worker keeps an offset table of its records in memory, so in a single run it can accept **at most $M$ records**.

In a real system a batch contains on the order of $2 \cdot 10^5$ records, and a single record can be as large as $10^9$ bytes. Finding the peak load by trying every possible value, or enumerating all partitions with dynamic programming over a "number of workers $\times$ position" table, is too slow. The goal is an algorithm that runs in a fraction of a second.

## Formal Statement

You are given a sequence of integers $a_1, a_2, \dots, a_N$ and two integers $K$ and $M$.

Split it into $t$ non-empty segments of consecutive elements:
$$[l_1, r_1], [l_2, r_2], \dots, [l_t, r_t], \quad l_1 = 1, \quad l_{j+1} = r_j + 1, \quad r_t = N,$$
so that the following conditions hold:

- $t \le K$ (at most $K$ workers; a worker that receives no records is not started);
- $r_j - l_j + 1 \le M$ for every $j$ (a segment contains at most $M$ records).

The load of the $j$-th segment is $S_j = \sum_{i=l_j}^{r_j} a_i$.

Minimize the **peak load** $\max_{1 \le j \le t} S_j$ and print its value. If no valid partition exists, print $-1$.

## Input Format

The first line contains three integers $N$, $K$ and $M$ — the number of records, the maximum number of workers, and the maximum number of records per worker.

The second line contains $N$ integers $a_1, a_2, \dots, a_N$ — the record sizes in bytes.

## Output Format

Print a single integer — the minimum possible peak load $\max_j S_j$, or $-1$ if no partition satisfying the conditions exists.

## Constraints

- $1 \le N \le 2 \cdot 10^5$;
- $1 \le K \le 10^9$, $1 \le M \le 10^9$ ($K$ and $M$ may exceed $N$);
- $1 \le a_i \le 10^9$.

The sum $\sum a_i$ can reach $2 \cdot 10^{14}$ and does not fit into a 32-bit type; the product $K \cdot M$ can reach $10^{18}$.

## Assumptions

All workers are assumed to have equal performance, running time is strictly proportional to the number of bytes, and worker startup cost, network transfer, and index merging overhead are ignored.

## Examples

**Example 1**

Input:
```
7 3 3
1 1 1 1 1 9 1
```

Output:
```
10
```

**Example 2**

Input:
```
7 3 2
1 1 1 1 1 9 1
```

Output:
```
-1
```

## Explanation of the Examples

*Example 1.* Without the limit $M$, a peak load of $9$ would be enough: segments $[1,1,1,1,1]$, $[9]$, $[1]$. But the first segment has five records while $M = 3$. The optimal partition is $[1,1,1]$, $[1,1]$, $[9,1]$ with loads $3$, $2$, $10$, so the peak is $10$. A peak of $9$ is impossible: the record $9$ must be alone in its segment (otherwise the load is at least $10$), the five ones to its left need at least two segments when $M = 3$, and the single one to its right needs one more, giving $4 > K = 3$ segments.

*Example 2.* With $M = 2$ and $N = 7$ records, at least $\lceil 7 / 2 \rceil = 4$ segments are required, but $K = 3$, so the answer is $-1$.
