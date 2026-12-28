# Moore–Hodgson Algorithm and Binary Heap

## Why Naive Greedy Fails

- **By deadline without revisions:** on the sample, $(5, 6)$ is picked first, leaving no room for either $(3, 7)$ ($5 + 3 > 7$) — only $2$ tasks instead of $3$.
- **Shortest duration first:** $(2, 11)$ takes $[0, 2]$ and one $(3, 7)$ takes $[2, 5]$, so the second $(3, 7)$ misses its deadline ($5 + 3 > 7$) — again $2$ instead of $3$.

## EDD Rule and Moore–Hodgson Algorithm

By the **EDD (Earliest Deadline First)** rule, any feasible subset of tasks can be executed in **non-decreasing order of deadlines** $d_1 \le \dots \le d_k$: swapping two adjacent tasks with $d_a > d_b$ never breaks feasibility.

Sort all tasks by non-decreasing $d_i$ and scan left to right while maintaining a **binary max-heap** of selected durations and their sum $\text{totalTime}$:
1. Push $p_i$ into the max-heap and set $\text{totalTime} \leftarrow \text{totalTime} + p_i$.
2. If $\text{totalTime} > d_i$, pop the maximum $p_{\max}$ from the heap and subtract it from $\text{totalTime}$.

Trace on $(5, 6), (3, 7), (3, 7), (2, 11), (7, 11)$:
- $(5, 6)$: heap $\{5\}$, sum $5 \le 6$;
- $(3, 7)$: sum $8 > 7 \Rightarrow$ pop $5$, heap $\{3\}$, sum $3$;
- $(3, 7)$: heap $\{3, 3\}$, sum $6 \le 7$;
- $(2, 11)$: heap $\{3, 3, 2\}$, sum $8 \le 11$;
- $(7, 11)$: sum $15 > 11 \Rightarrow$ pop $7$, heap $\{3, 3, 2\}$, sum $8$.

Result: heap size $3$, total time $8$.

## Invariant and Correctness

Let $S_i$ be the multiset in the heap after the first $i$ tasks (sorted by $d_i$), and $f(i, k)$ be the minimum total duration of a valid $k$-task schedule from $\{1, \dots, i\}$.

**Invariant:** if $S_i$ is ordered as $a_1 \le \dots \le a_m$, then $m = |S_i|$ is the maximum feasible count, every prefix sum $\sum_{r=1}^{k} a_r = f(i, k)$ for $k \le m$, and $S_i$ is valid in EDD order.

Adding $(p_i, d_i)$ applies $f(i, k) = \min(f(i - 1, k),\; f(i - 1, k - 1) + p_i)$, which inserts $p_i$ into the sorted differences $\{a_1, \dots, a_m\}$. All prefixes $k \le m$ stay $\le d_{i-1} \le d_i$. If $\text{totalTime} + p_i > d_i$, size $m + 1$ is infeasible, and evicting $p_{\max}$ keeps the $m$ smallest differences with sum $f(i, m) \le d_i$ while preserving all earlier deadlines.

## Complexity

- **Time:** $O(N \log N)$ for sorting plus at most $2N$ heap operations of $O(\log N)$, total $O(N \log N)$.
- **Space:** $O(N)$ for the task array and binary heap.
- **64-bit types:** with $N \le 200\,000$, $p_i \le 10^9$, and $d_i \le 10^{15}$, $\text{totalTime}$ can reach $2 \cdot 10^{14}$, requiring 64-bit `long`.
