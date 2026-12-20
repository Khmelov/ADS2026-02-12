## Euler Tour and Fenwick Tree

## Key Idea: Tree Linearization (Euler Tour)

To reduce subtree queries to range queries on a 1D array, we use the **Euler Tour** technique (Depth-First Search).

During DFS, we maintain a global counter `timer` (initially $0$). For each node $u$, we record two timestamps:
- `tin[u]` — the entry time of node $u$ (`++timer`);
- `tout[u]` — the value of `timer` when leaving node $u$ (after visiting all of its descendants).

**Key Invariant:** the set of nodes in the subtree of $u$ corresponds exactly to the contiguous range $[\text{tin}[u], \text{tout}[u]]$ in the linearized array.

## Processing Queries with a Fenwick Tree (Binary Indexed Tree)

After linearization, the problem reduces to two standard array operations on length $N$:
1. **Point update (`1 u delta`):** add $\Delta$ to the element at index `tin[u]`.
2. **Range sum (`2 u`):** compute the sum of elements on the range $[\text{tin}[u], \text{tout}[u]]$.

A Fenwick Tree supports both operations in $O(\log N)$ time:
- `add(idx, delta)` updates `tree[i]` while $i \le N$ with $i \leftarrow i + (i \ \& \ -i)$;
- `prefixSum(idx)` accumulates `tree[i]` while $i > 0$ with $i \leftarrow i - (i \ \& \ -i)$;
- the range sum on $[\text{tin}[u], \text{tout}[u]]$ is `prefixSum(tout[u]) - prefixSum(tin[u] - 1)`.

## Engineering Details

- **Iterative DFS:** on a degenerate tree (a chain of depth $N = 2 \cdot 10^5$), recursive DFS can trigger a `StackOverflowError` in Java. Using an explicit stack eliminates this risk.
- **64-bit Arithmetic:** the maximum subtree sum can reach $2 \cdot 10^5 \cdot 10^9 = 2 \cdot 10^{14}$, requiring `long` (Java) or `int64_t` (C++).

## Complexity Analysis

- **Time:**
  - Building the Euler Tour: $O(N)$.
  - Initializing the Fenwick Tree: $O(N \log N)$.
  - Processing $Q$ queries: $O(Q \log N)$.
  - **Total:** $O((N + Q) \log N)$.
- **Space:** $O(N)$ for the adjacency structure, `tin`/`tout` arrays, explicit DFS stack, and Fenwick Tree.