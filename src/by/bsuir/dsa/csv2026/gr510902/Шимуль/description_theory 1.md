# User Digital Profile Merging — Theory

## Data Model and Heuristics

The problem is modeled using a **Disjoint Set Union (Union-Find)** data structure where each set represents a connected profile of identifiers:

- `parent[x]` stores the parent of node `x`; for a set root, `parent[root] == root`.
- `size[root]` stores the number of elements in the tree rooted at `root` (initially `size[x] = 1` for all $1 \le x \le N$).

Two heuristics keep operations fast:
1. **Path Compression** in `find(x)` — flattens tree paths while walking toward the root (`parent[x] = parent[parent[x]]`).
2. **Union by Size** in `link(u, v)` — attaches the smaller tree under the larger one (`size[ra] >= size[rb]`) and adds `size[rb]` to `size[ra]`.

## Correctness Invariant

- At all times, the trees rooted at `parent` nodes partition $\{1, 2, \dots, N\}$ into disjoint sets.
- The sizes of all root components sum to $N$:
  $$\sum_{\text{root}} \text{size}[\text{root}] = N$$
- Two identifiers `u` and `v` belong to the same profile if and only if `find(u) == find(v)`.

## Complexity Analysis

- **Time:** each `find`, `link`, `check`, and `size` operation runs in amortized $O(\alpha(N))$, where $\alpha(N)$ is the inverse Ackermann function ($\alpha(N) \le 4$ for $N \le 200\,000$). Total time across $Q$ commands is $O(N + Q \cdot \alpha(N))$.
- **Space:** $O(N)$ for `parent` and `size` arrays. `long` is used for component sizes to avoid 32-bit overflow when scaling up.
