# Extent Allocator in a Block Group

## Background

File systems (ext4, XFS, etc.) split a volume into **block groups**. Free space inside a group is described by a bitmap: bit $i$ is $0$ if block $i$ is free and $1$ if it is in use. When a file needs a contiguous *extent* of $k$ blocks (reading and writing a single run is faster than scattered pieces), the allocator uses a **first-fit** policy and takes the leftmost free run that is long enough. When files are deleted, their blocks are released, and the fragmentation monitor periodically asks for the longest contiguous free run within a given range of blocks.

A linear scan of the bitmap costs $O(N)$ per operation. For a busy group with $2 \cdot 10^5$ blocks and $2 \cdot 10^5$ operations this is about $4 \cdot 10^{10}$ steps, and the allocator becomes a latency bottleneck. Each operation must be fast.

## Formal statement

There is an array of $N$ blocks numbered $1, \dots, N$. Initially all blocks are free. Process $Q$ operations of three types:

1. `1 k` — **allocate**. Find the minimum $s$ such that blocks $s, s+1, \dots, s+k-1$ exist ($s + k - 1 \le N$) and are all free. If such $s$ exists, mark these $k$ blocks as used and print $s$. Otherwise print `-1` and change nothing.
2. `2 s k` — **free**. Mark blocks $s, \dots, s+k-1$ as free. Blocks that are already free stay free (the operation is idempotent). Nothing is printed.
3. `3 l r` — **fragmentation report**. Print the length of the longest run of consecutive free blocks lying entirely inside the segment $[l, r]$. If the segment has no free blocks, print `0`. Runs that extend beyond $[l, r]$ are cut at the boundaries.

Assumptions: operations are applied strictly in order; file metadata, alignment and reservations are ignored; there are no other bitmap operations.

## Input format

The first line contains integers $N$ and $Q$ — the number of blocks in the group and the number of operations.

Each of the next $Q$ lines contains one operation in one of the formats `1 k`, `2 s k`, `3 l r`.

## Output format

For every operation of type `1` and type `3` print one integer (the result) on a separate line, in the order of the operations. Operations of type `2` print nothing. The test is guaranteed to contain at least one operation of type `1` or `3`.

## Constraints

- $1 \le N \le 2 \cdot 10^5$, $1 \le Q \le 2 \cdot 10^5$
- type 1: $1 \le k \le N$
- type 2: $1 \le k \le N$, $1 \le s$, $s + k - 1 \le N$
- type 3: $1 \le l \le r \le N$

## Examples

### Example 1

**Input:**
```text
10 8
1 3
1 4
1 5
2 1 3
3 1 10
1 3
3 1 10
3 1 7
```

**Output:**
```text
1
4
-1
3
1
3
0
```

**Explanation:**
Blocks $1..3$ and $4..7$ are allocated; $8..10$ (3 blocks) are free, so `1 5` gives `-1`. After freeing $1..3$ the free runs are $1..3$ and $8..10$: the longest is $3$. Allocation `1 3` takes the leftmost suitable run $1..3$, answer `1`. Now only $8..10$ is free (answer $3$ for the whole disk) and $[1, 7]$ has no free blocks — `0`.

### Example 2

**Input:**
```text
8 9
1 2
1 2
1 2
1 2
2 3 2
2 7 2
1 3
3 1 8
1 2
```

**Output:**
```text
1
3
5
7
-1
2
3
```

**Explanation:**
The disk is filled with 2-block extents. After freeing $3..4$ and $7..8$ there are $4$ free blocks, but the longest contiguous run is $2$, so a 3-block extent cannot be allocated (`-1`) — this is fragmentation. Query `1 2` takes the leftmost run, starting at block $3$.

### Example 3

**Input:**
```text
1 6
1 1
1 1
2 1 1
3 1 1
2 1 1
1 1
```

**Output:**
```text
1
-1
1
1
```

**Explanation:**
The only block is allocated (`1`); a second allocation is impossible (`-1`). After freeing it, the report gives `1`. Freeing an already free block changes nothing, and allocation returns `1` again.
