# Minimizing Peak Load in Circular Log Sharding

### Context and Problem Statement
A distributed storage system maintains a circular write-ahead log (ring WAL) consisting of $N$ consecutive segments with weights $A_0, A_1, \dots, A_{N-1}$ (size in bytes). The log is physically closed into a ring: segment $0$ follows segment $N-1$.

For parallel recovery, the ring must be partitioned into $K$ non-empty contiguous arcs (partitions), one per worker. Each partition incurs a fixed metadata overhead $H$ (header/checksum), so the load of a partition is $H + \sum A_i$ over its assigned segments.

It is required to choose the partition starting boundaries to minimize the maximum load on a single worker (peak load).

### Input Format
The first line contains three integers:
*   $K$ — the number of partitions ($1 \le K \le N$);
*   $H$ — the per-partition overhead ($0 \le H \le 10^9$);
*   $M$ — the number of RLE blocks ($1 \le M \le 200$).

The next $M$ lines each contain two integers $v_i$ and $c_i$ ($1 \le v_i \le 10^9$, $1 \le c_i \le 10^5$). This means there are $c_i$ consecutive segments of size $v_i$. It is guaranteed that the total number of segments $N = \sum c_i$ satisfies $K \le N \le 100\,000$. The sum of all weights fits into a 64-bit integer.

### Output Format
Output a single integer — the minimum possible maximum load on a single partition.

### Example
**Input:**
3 5 2
1 4
3 2

**Output:**
9

**Explanation:**
The log expands to a ring $[1, 1, 1, 1, 3, 3]$. Overhead $H=5$, $K=3$ partitions. The optimal ring cut is: $[3]$ (load 8), $[3, 1]$ (load 9), $[1, 1, 1]$ (load 8). Peak load is 9. It cannot be less because the total load is $10 + 3 \cdot 5 = 25$, and a peak of 8 is insufficient to hold the third partition.