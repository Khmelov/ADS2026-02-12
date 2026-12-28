---
title: Sliding Window
weight: 1
authors: []
created: 2026
---

## Solution Idea

Enumerating all log fragments requires $O(N^2)$ time. We optimize this using the sliding window technique.

Maintain two boundaries $l$ and $r$, the current report size $C$, the number of errors $E$, and a frequency array $cnt$.

When adding an entry, include its payload size. Add metadata only when a microservice first appears in the window.

While $C>B$, remove entries from the left. When the last entry of a microservice is removed, subtract its metadata size.

If $E>0$, update the best answer according to the selection criteria.

## Correctness

Adding entries increases the window size. Therefore, both boundaries move only to the right.

For each right boundary, the algorithm finds the longest fragment satisfying the size constraint or an empty window. If it contains no errors, neither do its suffixes.

Therefore, the optimal answer is guaranteed to be found.

## Complexity

Each entry is added and removed at most once.

* Time — $O(N+M)$.
* Space — $O(N+M)$.