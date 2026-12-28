# Installation of Packages in a Software Environment

### 1. Model and Key Invariants

The problem is modeled as a directed graph $G=(V,E)$, where vertices represent packages and an edge $u \to v$ means that package $u$ requires package $v$ to be installed first.

Only vertices in $V_{reach}$, reachable from vertex $1$, are considered. They can be found using iterative DFS. All other vertices do not affect the result.

To construct the installation order, the graph is reversed: an edge $v \to u$ means that installing package $v$ makes package $u$ eligible for installation.

**Key invariants:**

1. A vertex becomes available for installation when all its dependencies have been processed (its indegree is zero).
2. At each step, the available vertex with the smallest number is selected, guaranteeing the lexicographically smallest installation order.
3. If not all required vertices have been processed when the traversal finishes, the graph contains a cycle and installation is impossible.

### 2. Correctness

The installation order is constructed using Kahn's algorithm with a minimum priority queue (`PriorityQueue`).

A vertex is added to the queue only after all its dependencies have been processed. Therefore, the resulting sequence satisfies all installation requirements.

Selecting the smallest available vertex at each step guarantees the lexicographically smallest valid sequence.

If all vertices in $V_{reach}$ have been processed, a valid installation order exists. Otherwise, a cycle is present in the required subgraph, and `-1` must be output.

The minimum parallel installation time is determined by the length of the longest dependency chain. It is calculated using dynamic programming during the topological traversal:

$$dp[u]=1+\max_{v\in Dependencies(u)}dp[v]$$

For packages without dependencies, $dp[u]=1$. The final installation time is:

$$T=dp[1]$$

Since each installation takes exactly one unit of time and independent packages can be installed in parallel, this value represents the minimum possible completion time.

### 3. Complexity Analysis

Let $N$ be the number of packages and $M$ the number of dependency rules.

- **Time complexity:** $O(N+M\log M+(N+M)\log N)$. Sorting edges to remove duplicates takes $O(M\log M)$, while priority queue operations during the topological traversal take $O((N+M)\log N)$.
- **Space complexity:** $O(N+M)$. The algorithm stores the graph, state and DP arrays, the DFS stack, the priority queue, and auxiliary arrays.

Iterative DFS is used instead of recursive DFS to avoid stack overflow on graphs with large traversal depth.