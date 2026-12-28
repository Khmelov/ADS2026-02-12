# Minimizing WAL Segment Replay Time in Database Recovery

In modern databases and message brokers (such as PostgreSQL or Kafka), all changes are first written to a special Write-Ahead Log (WAL) before being saved to the main data files. Each byte position in this log has a sequential offset called an LSN (Log Sequence Number).

When a server crashes and restarts, the database must replay all records from offset $0$ to a target offset $T$ without missing a single byte. Due to network retries on timeouts and asynchronous replication from multiple nodes, $N$ WAL segments accumulate in the recovery buffer.

Each segment $i$ covers a continuous half-open byte range $[l_i, r_i)$ and takes $w_i$ microseconds of CPU time to verify its CRC32 checksum and apply the changes to memory. Segments can overlap or be nested inside one another in any way.

**Assumptions:**
- Replaying an already applied part of the log does not corrupt the data (the operation is idempotent), but the full cost $w_i$ is still spent for every selected segment.
- The order in which the engine applies the chosen segments does not affect the total time (the buffer sorts them by $l_i$).
- Partial reads are not allowed: the CRC32 checksum must be verified for the entire segment.

Under high load, the number of segments $N$ reaches $2 \cdot 10^5$, and the target offset $T$ reaches $10^9$. Brute force or $O(N^2)$ dynamic programming is too slow and exceeds the database startup timeout. Write an algorithm that selects a subset of WAL segments covering the entire half-open interval $[0, T)$ without gaps (meaning every point $x \in [0, T)$ belongs to at least one chosen segment $[l_i, r_i)$) with the minimum total replay time.

## Input Format

The first line contains two integers $N$ and $T$ ($1 \le N \le 2 \cdot 10^5$, $1 \le T \le 10^9$) — the number of available WAL segments and the right boundary of the target recovery range $[0, T)$.

The next $N$ lines describe the segments. Each line contains three integers $l_i$, $r_i$, and $w_i$ ($0 \le l_i < r_i \le T$, $1 \le w_i \le 10^9$) — the start offset, end offset (exclusive), and replay time in microseconds. The segments are given in arbitrary order; duplicate intervals with the same or different costs may appear.

## Output Format

Print a single integer — the minimum total time in microseconds required to completely cover the range $[0, T)$.

If it is impossible to cover the entire range $[0, T)$ (there is an unrecoverable gap in the log), print `-1`.

## Examples

### Example 1

**Input:**

    5 10
    0 4 10
    0 6 25
    3 8 12
    5 10 15
    7 10 8

**Output:**

    30

### Example 2

**Input:**

    3 10
    0 4 5
    5 10 5
    2 4 3

**Output:**

    -1

## Explanation

In the first example, it is optimal to pick three segments:
1. $[0, 4)$ for $10$ microseconds;
2. $[3, 8)$ for $12$ microseconds (overlaps with the first on $[3, 4)$, covering $[0, 8)$ together);
3. $[7, 10)$ for $8$ microseconds (covers the remaining $[8, 10)$).

The total time is $10 + 12 + 8 = 30$ microseconds. Picking $[0, 6)$ and $[5, 10)$ would take $25 + 15 = 40$ microseconds.

In the second example, no segment covers the interval $[4, 5)$, so the log $[0, 10)$ cannot be fully recovered, and the answer is `-1`.
