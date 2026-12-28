## Core Idea: Offline Processing and Time Reversal

A standard **Disjoint Set Union (DSU)** structure supports merging connected components (`unite`) and connectivity queries (`find`) in nearly constant amortized time, but it **does not support edge deletions**.

Because the entire event log $e_1, \dots, e_Q$ is known upfront (an *offline* problem), we can **reverse time**:

1. Instead of deleting edges from $j = 1$ to $Q$, start from the final network state **after all $Q$ events**, containing only the links that never failed.
2. Initialize a DSU over $N$ isolated vertices, storing the total component weight `weight[root]` at each root and maintaining a global `maxWeight` initialized to $\max_{1 \le i \le N} w_i$.
3. Merge all surviving edges (those absent from $e_1, \dots, e_Q$) in the DSU.
4. Iterate backward through the event log from $j = Q$ down to $1$:
   * The current DSU state matches the exact topology immediately **after** event $j$, so `ans[j]` is `maxWeight` if `maxWeight` $\ge K$, or `-1` otherwise.
   * After recording the answer, "undo" failure $j$ by restoring edge $e_j$ via `unite(u[e_j], v[e_j])`.

## Handling Duplicate Events and Parallel Edges

* **Duplicate events:** If edge $e$ first failed at index $t = \text{firstFail}[e]$ and appeared again at a later index $j > t$, its state changed only at step $t$ in forward time. Thus, during the reverse scan, we restore edge $e_j$ **if and only if** $j = \text{firstFail}[e_j]$.
* **Parallel edges:** Every edge has a distinct index $1 \dots M$. Redundant links between the same pair $(u, v)$ are tracked independently; merging two vertices that are already in the same component is a safe no-op.

## Invariant and Correctness

Before processing index $j$ in the reverse loop, the following **invariant** holds: the DSU partition equals the connected components of $G_j = (V, E \setminus \{e_1, \dots, e_j\})$, and `maxWeight` equals the maximum component weight in $G_j$.

* **Base case ($j = Q$):** Exactly the edges $E \setminus \{e_1, \dots, e_Q\}$ are present.
* **Inductive step ($j \to j - 1$):** $G_{j-1}$ differs from $G_j$ by adding edge $e_j$ if and only if $e_j \notin \{e_1, \dots, e_{j-1}\}$ (equivalently, $j = \text{firstFail}[e_j]$). Since merging components only increases weights, `maxWeight` is accurately maintained in $O(1)$ time via `Math.max(maxWeight, weight[newRoot])`.

## Complexity Analysis

With **path compression** and **union by size**:

* **Time complexity:** $O\bigl(N + (M + Q)\,\alpha(N)\bigr)$, where $\alpha(N)$ is the inverse Ackermann function ($\alpha(N) \le 4$ for all practical $N$).
* **Space complexity:** $O(N + M + Q)$ to store the graph, event sequence, `firstFail`, DSU arrays, and output buffer.