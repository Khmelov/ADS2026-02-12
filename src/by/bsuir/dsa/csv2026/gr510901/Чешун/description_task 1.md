# Compacting Batch Buffer with Byte, Key, and Timeout Limits

A streaming event ingestion service buffers entity state updates with in-batch compaction before writing to storage. Records arrive in chronological order: $1, 2, \dots, N$. Each record $i$ has a timestamp $t_i$ (in milliseconds), an entity key $k_i$, and an updated state size $b_i$ (in bytes).

If a record with an entity key $k_j$ already present in the current unflushed batch arrives again, it overwrites that key's previous size within the active batch: for each distinct key $k$ present in the batch, only its latest size is kept, and the active batch's byte size equals the sum of latest sizes across all distinct keys currently in the batch.

The buffer builds disjoint contiguous batches $[l, r]$ ($1 \le l \le r \le N$). Starting from the first unflushed record $l$, the buffer greedily appends subsequent records $r + 1, r + 2, \dots$ while provisionally checking candidate record $x = r + 1$ against the current batch $[l, r]$ satisfies all three conditions:
1. **Byte budget:** compacted byte size of the batch including $x$ does not exceed $B_{\max}$.
2. **Distinct key limit:** number of distinct keys in the batch including $x$ does not exceed $K$.
3. **Linger timeout:** elapsed time from the first record $l$ of the current batch to candidate $x$ does not exceed $T_{\max}$ milliseconds ($t_x - t_l \le T_{\max}$).

If checking candidate $x$ violates at least one of these three conditions, the current batch state is not mutated: batch $[l, r]$ is closed and flushed (or flushes when the stream ends at $r = N$), and record $x$ becomes the first record ($l_{\text{next}} = r + 1$) of the next batch.

For each flushed batch $[l, r]$, we record:
* compacted batch byte size: $\operatorname{bytes}(l, r) = \sum_{k \in \operatorname{keys}(l, r)} \operatorname{lastSize}_{[l, r]}(k)$;
* hold duration until flush: $\operatorname{hold}(l, r) = t_r - t_l$ ms.

After processing the entire stream, output three integers:
1. total number of flushed batches $M$;
2. maximum compacted byte size across all $M$ batches ($\max \operatorname{bytes}(l, r)$);
3. total hold duration across all $M$ batches ($\sum \operatorname{hold}(l, r)$).

Assume that:
* every single record $i$ satisfies $b_i \le B_{\max}$ and $K \ge 1$, so every batch contains at least one record;
* timestamps are non-decreasing: $t_1 \le t_2 \le \dots \le t_N$;
* byte sizes and cumulative values may exceed 32-bit integer limits, so 64-bit integers are required.

## Input Format

The first line contains four integers: $N$, $K$, $B_{\max}$, and $T_{\max}$ ($1 \le N \le 2 \cdot 10^5$, $1 \le K \le N$, $1 \le B_{\max} \le 10^{11}$, $0 \le T_{\max} \le 3600000$).

Each of the next $N$ lines contains three integers: $t_i$, $k_i$, and $b_i$ ($0 \le t_1 \le t_2 \le \dots \le t_N \le 2 \cdot 10^{12}$, $1 \le k_i \le 10^9$, $1 \le b_i \le B_{\max}$).

## Output Format

Output three space-separated integers: the number of batches, the maximum compacted batch byte size, and the total hold duration in milliseconds.

## Constraints

* $1 \le N \le 2 \cdot 10^5$
* $1 \le K \le N$
* $1 \le B_{\max} \le 10^{11}$
* $0 \le T_{\max} \le 3600000$
* $0 \le t_1 \le t_2 \le \dots \le t_N \le 2 \cdot 10^{12}$
* $1 \le k_i \le 10^9$
* $1 \le b_i \le B_{\max}$

## Examples

### Example 1

**Input:**
5 2 10 500 
100 1 7 
150 1 2 
250 2 6 
300 3 2 
500 1 5
**Output:**
2 8 350