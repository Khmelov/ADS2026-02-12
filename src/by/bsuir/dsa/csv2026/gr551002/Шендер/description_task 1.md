# Write-Ahead Log (WAL) Batch Packing

## Context and Problem Statement

A storage engine receives a stream of $N$ sequential Write-Ahead Log (WAL) records, numbered from $1$ to $N$ in the exact chronological order of their arrival. The $i$-th record has a payload size of $a_i$ bytes.

To reduce the number of I/O system calls, the writer agent groups consecutive records into **batches**, preserving their original arrival order:

1. Each batch is prefixed with a fixed-size header of $H$ bytes (batch metadata and checksum). Thus, the raw byte size of a batch containing records from index $l$ to $r$ inclusive ($1 \le l \le r \le N$) is:
   $$S(l, r) = H + \sum_{i=l}^{r} a_i$$
2. The NVMe SSD hardware controller writes data in physical pages of size $P$ bytes. Any batch of raw size $S$ occupies an integer number of physical pages:
   $$\text{pages}(S) = \left\lceil \frac{S}{P} \right\rceil$$
   Any unused space in the last page of a batch is zero-padded and cannot be shared with the next batch.
3. Due to write-buffer limits, the raw size of a single batch must not exceed $L$ bytes: $S(l, r) \le L$. Reordering records is prohibited.

A brute-force search over all $2^{N-1}$ partitions takes $O(2^N)$ time and is infeasible, while greedy heuristics (fitting each batch into a single page or packing up to the limit $L$) waste pages due to page-alignment padding.

Partition all $N$ records into contiguous disjoint batches so as to **minimize the total number of physical pages** written to disk, or report that no valid partition exists.

## Input Format

The first line contains four integers $N$, $P$, $H$, and $L$ — the number of log records, the physical page size in bytes, the header size per batch in bytes, and the maximum allowed raw batch size in bytes, respectively.

The second line contains $N$ integers $a_1, a_2, \dots, a_N$ — the payload sizes of the records in arrival order.

## Output Format

Print a single integer — the minimum total number of physical pages required to write all $N$ records. If at least one record cannot fit into any valid batch, print `-1`.

## Constraints

* $1 \le N \le 5000$
* $1 \le P \le 10^9$
* $0 \le H \le 10^9$
* $1 \le L \le 10^{12}$
* $1 \le a_i \le 10^9$ for all $1 \le i \le N$

## Examples

### Example 1
**Input:**
```text
3 100 10 200
60 35 60
```
**Output:**
```text
2
```
**Explanation:** Placing each record into a separate batch (sizes $70$, $45$, $70$) requires $1 + 1 + 1 = 3$ pages. Grouping all three records into one batch yields a raw size of $S(1, 3) = 10 + 60 + 35 + 60 = 165 \le 200$ bytes, which takes $\lceil 165 / 100 \rceil = 2$ pages.

### Example 2
**Input:**
```text
4 100 10 200
70 20 70 20
```
**Output:**
```text
2
```
**Explanation:** Greedily packing the first three records into one batch ($S(1, 3) = 170 \rightarrow 2$ pages) leaves the fourth record in its own batch ($S(4, 4) = 30 \rightarrow 1$ page), totaling $3$ pages. The optimal partition uses two batches $[70, 20]$ and $[70, 20]$ of size $10 + 90 = 100$ bytes each, taking $1 + 1 = 2$ pages.