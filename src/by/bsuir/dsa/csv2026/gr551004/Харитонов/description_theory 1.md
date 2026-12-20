## Model and Data Structures

The sequence of intervals is naturally represented as a **doubly linked list** backed by index arrays `prev[i]` and `next[i]`, accompanied by a boolean array `alive[i]`. This allows finding active neighbors of any entry, removing suppressed records, and relinking pointers in $O(1)$ time without dynamic allocations.

List invariant: for any two adjacent active entries $u$ and $v = \text{next}[u]$, $s_u \neq s_v$. When suppressing an active internal node $i$ with neighbors $L = \text{prev}[i]$ and $R = \text{next}[i]$ satisfying $s_L = s_R$:
1. Nodes $i$ and $R$ are marked as deleted (`alive[i] = alive[R] = false`).
2. The duration of node $L$ is updated: $d_L \leftarrow d_L + d_i + d_R$.
3. List links are redirected to the right neighbor of $R$ ($R' = \text{next}[R]$): $\text{next}[L] = R'$ and, if $R'$ exists, $\text{prev}[R'] = L$.

Since $s_L = s_R \neq s_{R'}$, the invariant of distinct adjacent states is automatically preserved.

## Correctness of the Greedy Algorithm

Each valid operation reduces the number of active entries by exactly $2$. Therefore, minimizing the final number of entries is equivalent to performing the maximum number of operations whose total cost does not exceed $E$.

At each step, among all active internal nodes with $s_{\text{prev}[i]} = s_{\text{next}[i]}$, we select the node with the **minimum** duration $d_i$:
- If $d_i$ exceeds the remaining budget $E$, no other valid candidate can fit into the budget either, so the process terminates.
- Suppressing node $i$ does not increase the suppression cost of any other untouched node, while the absorbing node $L$ increases its duration ($d_L' > d_L$), which is advantageous since $d_L$ was already at least $d_i$. Furthermore, merging $L$ and $R$ places $\text{prev}[L]$ and $\text{next}[R]$ adjacent to $L$, which can only create new matching-state neighbor pairs.

Hence, greedily suppressing the shortest valid spike guarantees both the maximum number of operations (minimum remaining entries) and the minimum total distortion.

## Implementation and Complexity Analysis

A **binary min-heap** storing pairs $(d_i, i)$ with lazy deletion is used to extract the minimum candidate:
- Initially, all indices $i \in [2, N - 1]$ with $s_{i-1} = s_{i+1}$ are pushed into the heap.
- When popping $(d, i)$ from the heap, we validate that `alive[i]` is true, $d_i = d$ (filtering out stale entries whose duration increased after absorbing neighbors), both neighbors $L = \text{prev}[i]$ and $R = \text{next}[i]$ exist, and $s_L = s_R$.
- After merging $L$ with $i$ and $R$, node $L$ itself is checked: if both $\text{prev}[L]$ and $\text{next}[L]$ exist and have equal states, $(d_L, L)$ is pushed into the heap.

Each merge removes $2$ nodes, so at most $\lfloor (N - 1) / 2 \rfloor$ merges occur. At most $O(N)$ entries are ever pushed into the heap, and each is popped once.
- **Time complexity:** $O(N \log N)$.
- **Space complexity:** $O(N)$.