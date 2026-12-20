# Backup Archive Capacity

## Context and problem statement

A backup service writes a sequence of preprocessed data blocks into archive volumes. The blocks are ordered as required by the restore module. To enable streaming writes without reordering blocks, each volume contains a contiguous portion of that sequence. A block cannot be split across volumes.

The storage system allows at most $K$ volumes with the same payload capacity limit. An excessively large limit reserves unnecessary storage space, whereas an excessively small limit makes it impossible to store all blocks. The service needs to compute the smallest feasible limit. With thousands of blocks, enumerating all possible partitions or all possible capacity values is impractical.

You are given the sizes of $N$ blocks $a_1, a_2, \ldots, a_N$ in bytes. Partition the entire sequence into $q$ nonempty contiguous groups, where $1 \le q \le K$. Each block must belong to exactly one group. Let the group boundaries be $0 = p_0 < p_1 < \ldots < p_q = N$.

An integer capacity limit $C$ is feasible if every group $j$ satisfies

$$\sum_{i=p_{j-1}+1}^{p_j} a_i \le C, \qquad 1 \le j \le q.$$

Find the smallest integer $C$ for which a feasible partition exists.

Assume that block sizes already account for compression; volume headers, alignment, and metadata are ignored. Using exactly $K$ volumes is not required. Blocks cannot be reordered, skipped, or split. Unused capacity is allowed.

## Input

The first line contains two integers $N$ and $K$ — the number of blocks and the maximum allowed number of volumes.

The second line contains $N$ integers $a_1, a_2, \ldots, a_N$ — the block sizes in bytes, in their original order.

## Constraints

- $1 \le N \le 2 \cdot 10^3$;
- $1 \le K \le N$;
- $1 \le a_i \le 10^{12}$ for all $1 \le i \le N$;
- sizes may repeat and need not be sorted.

An empty sequence is not allowed. The sum of the block sizes is at most $2 \cdot 10^{15}$, so 64-bit integers are required for sizes, sums, and the answer.

## Output

Print one integer — the minimum capacity limit $C$ in bytes. Do not print the partition itself. No rounding is required. An answer exists for every valid input because all blocks can be stored in a single volume whose capacity equals their total size.

## Example 1

**Input**

```text
5 3
10 20 30 40 50
```

**Output**

```text
60
```

With a capacity limit of $60$, three volumes can be created: $[10,20,30]$, $[40]$, $[50]$. With a limit of $59$, the first three blocks cannot fit together, and any two of the last three blocks exceed the limit. Therefore, at least four volumes are required.

## Example 2

**Input**

```text
4 2
8 1 1 8
```

**Output**

```text
9
```

The partition $[8,1]$, $[1,8]$ yields a capacity limit of $9$. The total size is $18$, so two smaller volumes cannot hold all the data.
