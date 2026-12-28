---
title: Compacting Batch Buffer with Byte, Key, and Timeout Limits
weight: 1
authors:
- Problem Author
created: 2026
---

In streaming event ingestion, buffering records before flushing to storage often includes **in-batch compaction**: if the same entity key is updated multiple times within an open batch window, only its latest state size is retained in the flushed batch.

## Greedy Flushing and Constraint Behavior

Consider an active batch starting at index $l$ (at timestamp $t_l$) and the next candidate record $x = r + 1$. Appending $x$ requires three conditions to hold simultaneously:

1. **Linger timeout:** $t_x - t_l \le T_{\max}$. Since timestamps are non-decreasing ($t_1 \le t_2 \le \dots \le t_N$), $t_x - t_l$ is monotonically non-decreasing in $x$.
2. **Distinct key budget:** $|\operatorname{keys}(l, x)| \le K$. Adding $x$ either leaves the distinct key count unchanged (if $k_x$ is already in the active batch) or increases it by $1$.
3. **Compacted byte budget:** $\operatorname{bytes}(l, x) \le B_{\max}$.

A subtle property of the third rule is that when an existing key $k_x$ reappears, its previous size $\operatorname{prev}(k_x)$ is overwritten by $b_x$, changing the active byte size by

$$\Delta B = b_x - \operatorname{prev}(k_x)$$

When $b_x < \operatorname{prev}(k_x)$, the batch byte size actually **decreases** ($\Delta B < 0$), yet all three checks must still pass because $x$ might exceed $T_{\max}$.

## Non-Mutating Provisional Check

A common implementation bug is mutating the active map and byte counter before checking the limits and then attempting a partial rollback. Instead, compute the provisional next state before modifying anything:

$$
\begin{aligned}
\operatorname{prev} & = \begin{cases} \operatorname{keySize}[k_x], & \text{if } k_x \in \operatorname{keySize} \\ 0, & \text{otherwise} \end{cases} \\
\operatorname{nextKeys} & = |\operatorname{keySize}| + \mathbb{I}[k_x \notin \operatorname{keySize}] \\
\operatorname{nextBytes} & = \operatorname{curBytes} - \operatorname{prev} + b_x
\end{aligned}
$$

If $t_x - t_l \le T_{\max}$, $\operatorname{nextKeys} \le K$, and $\operatorname{nextBytes} \le B_{\max}$, record $x$ is committed ($\operatorname{keySize}[k_x] \leftarrow b_x$, $\operatorname{curBytes} \leftarrow \operatorname{nextBytes}$). Otherwise, batch $[l, r]$ is flushed without mutation, and $x$ starts the next batch.

## Complexity and Implementation Notes

* **Time complexity:** $O(N)$ expected (or $O(N \log K)$ with a balanced search tree), since each of the $N$ records is evaluated and inserted into an active batch once.
* **Space complexity:** $O(N)$ to store the input stream and $O(K)$ auxiliary memory for the active batch map.
* **Integer overflow:** with $N \le 2 \cdot 10^5$ and $B_{\max} \le 10^{11}$, batch byte totals and cumulative hold times can exceed 32-bit signed limits, requiring 64-bit integers (`long`).