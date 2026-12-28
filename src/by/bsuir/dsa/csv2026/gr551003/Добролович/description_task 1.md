# Tiered Storage Defragmentation

## Context

A contiguous SSD region holds $N$ blocks of equal size. An analytics service has assigned each block a tier (hot, warm or cold) and knows when it was last accessed. To speed up sequential reads, a background process must put the blocks into the required order. Every move wears the drive, so there should be as few of them as possible.

## Task

The blocks must be arranged:

1. by tier $tier$ in ascending order: hot ($1$), warm ($2$), cold ($3$);
2. within the same tier, by access time $time$ in descending order (most recently used first);
3. with equal tier and time, by $id$ in ascending order.

One operation swaps any two blocks, not necessarily adjacent ones. Find the minimum number of operations after which the blocks are in the required order.

Assume that a RAM buffer is available for swapping, all swaps cost the same, and neither the blocks nor their attributes change during defragmentation.

## Input

The first line contains an integer $N$. Each of the next $N$ lines contains three space-separated integers: $id$, $tier$, $time$. The lines follow the current order of the blocks on disk.

## Output

A single integer: the minimum number of swaps.

## Constraints

- $1 \le N \le 2 \cdot 10^5$
- $1 \le id \le 10^9$, all $id$ values are distinct
- $tier \in \{1, 2, 3\}$, some tiers may be absent
- $0 \le time \le 10^{18}$ (64-bit integer)

## Example

Input:

```
5
101 2 50
102 1 10
103 3 70
104 1 90
105 2 50
```

Output:

```
3
```

## Explanation

The required order is $104, 102, 101, 105, 103$. Block $102$ is already in place; the other four form a single permutation cycle, which takes $3$ swaps.
