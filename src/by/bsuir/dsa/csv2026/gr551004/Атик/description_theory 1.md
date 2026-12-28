---
title: First-Fit Container Cluster Scheduler
weight: 1
authors:
- Karim Salehovich Ateeq, group 551004
created: 2026
---

## Why Simpler Structures Fail

* **Linear scan:** `ALLOC` and `STATS` take $O(N)$, yielding $O(N \cdot Q) \approx 4 \cdot 10^{10}$ (TLE).
* **Binary heap:** returns the node with *maximum* RAM (Worst-Fit), not the *smallest index* in $[l, r]$ with $\text{free}[k] \ge \text{req}$.
* **Fenwick tree:** cannot answer arbitrary range-max queries under both increments and decrements.

## Model and Invariants

Combine a **Segment Tree** over $\text{free}[1 \dots N]$ with a **Hash Table** `active: id -> (node, req)`:

* Each tree node $v$ covering $[tl, tr]$ stores 64-bit (`long`) aggregates:

$$
\text{sum}[v] = \sum_{i=tl}^{tr} \text{free}[i], \qquad \text{max}[v] = \max_{tl \le i \le tr} \text{free}[i]
$$

* Pull invariant: $\text{sum}[v] = \text{sum}[2v] + \text{sum}[2v+1]$, $\text{max}[v] = \max(\text{max}[2v], \text{max}[2v+1])$.
* Calling `active.remove(id)` on `FREE` automatically enforces idempotency in $O(1)$ expected time.

## Segment Tree Descent in $O(\log N)$

> Instead of binary search over range-max in $O(\log^2 N)$, run a direct left-first descent `findFirstFit(v, tl, tr, l, r, req)`.

1. **Pruning:** if $tr < l$, $tl > r$, or $\text{max}[v] < \text{req}$, return `-1`.
2. **Leaf ($tl = tr$):** return $tl$.
3. **Recursion:** query left child $[tl, tm]$ first; if result $\ne -1$, return immediately, else query $[tm+1, tr]$.

![Segment Tree descent](img/segment_tree_first_fit.png)

## Correctness and Complexity

The left subtree always covers smaller indices, so the descent returns the minimum valid $k \in [l, r]$. Any range $[l, r]$ splits into $O(\log N)$ canonical nodes: nodes with $\text{max}[v] < \text{req}$ prune in $O(1)$, and the **leftmost** canonical node with $\text{max}[v] \ge \text{req}$ is guaranteed to contain a valid leaf — descending along one root-to-leaf path of length $O(\log N)$ with no backtracking.

* **Time:** $O(N)$ build, $O(\log N)$ per `ALLOC` / `FREE` / `STATS`, total $O(N + Q \log N)$.
* **Space:** $O(N + Q)$ ($4N$ `long` tree arrays + `HashMap`).
* **Overflow:** $\text{sumFree} \le 2 \cdot 10^{14} > 2^{31} - 1$, requiring 64-bit `long`.