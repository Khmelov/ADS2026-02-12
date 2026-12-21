# Minimum Number of Swaps and Permutation Cycles

Ordinary sorting answers the question of **what order** the elements should be in. When every disk write is costly, a different question matters: **how many swaps** it takes to reach that order.

## Reduction to a Permutation

Sort a copy of the blocks by a composite key: tier ascending, time descending, identifier ascending. Since all identifiers are distinct, the order is unique.

Let $p_i$ be the current position of the block that must end up at position $i$. The array $p$ is a permutation that splits into disjoint cycles: $i \to p_i \to p_{p_i} \to \dots \to i$.

## The Key Invariant

Let $C$ be the number of cycles. Swapping two elements changes $C$ by exactly $1$:

- if the elements belong to the same cycle, it splits in two;
- if they belong to different cycles, the two cycles merge.

## Why the Answer Is $N - C$

**Lower bound.** In a sorted array every element forms its own cycle, so $C = N$. One swap increases $C$ by at most $1$, hence at least $N - C$ swaps are required.

**Achievability.** While there is a cycle longer than $1$, put one of its elements in place. This increases $C$ by $1$. So a cycle of length $L$ is fixed with $L - 1$ swaps, which gives in total

$$\sum (L - 1) = N - C.$$

## Example

For $p = [4, 2, 1, 5, 3]$ there are two cycles: $1 \to 4 \to 5 \to 3 \to 1$ and $2 \to 2$. The answer is $5 - 2 = 3$.

## Complexity

Sorting takes $O(N \log N)$ and traversing the cycles takes $O(N)$, since each position is visited once. Memory is $O(N)$.