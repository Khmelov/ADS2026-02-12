# Theory: Bridges in a Graph

A **bridge** is an edge whose removal makes the graph disconnected. In this problem we need the bridges that separate vertices $1$ and $n$.

## Idea

Run a depth-first search (DFS) from vertex $1$. For every vertex $v$ store:

- $tin[v]$ — the order in which $v$ is entered;
- $low[v]$ — the minimum $tin$ reachable from the subtree of $v$ by going down tree edges and using **at most one** back edge (not the edge we used to enter $v$).

A tree edge $(p, v)$, where $p$ is the parent of $v$, is a bridge if and only if
$$low[v] > tin[p].$$

**Why it works.** If $low[v] > tin[p]$, nothing in the subtree of $v$ can reach $v$'s ancestors by another route, so $(p, v)$ is the only connection between that subtree and the rest of the graph. If $low[v] \le tin[p]$, a back edge leads from the subtree to $p$ or above, so $(p, v)$ can be bypassed. Non-tree (back) edges are never bridges: together with the tree path they lie on a cycle.

## Only bridges between $1$ and $n$

A bridge separates $1$ from $n$ if and only if it lies on the path from $1$ to $n$. So it is enough to take the bridges on the path in the **DFS tree**: climb from $n$ to $1$ through parents and check $low[v] > tin[p]$ for each edge $(p, v)$.

## Pitfalls

- **Parallel links.** Skip the parent edge **by edge id**, not by parent vertex. Otherwise a second link between the same two vertices is not counted as a bypass and would be wrongly reported as a bridge.
- **Recursion depth.** DFS depth can reach $n = 2 \cdot 10^5$, and a recursive implementation often overflows the stack. Use an iterative DFS with an explicit stack and a per-vertex pointer to the current edge.

## Complexity

Every vertex and edge is processed $O(1)$ times; sorting the answer costs $O(k \log k)$ with $k \le n - 1$.

- Time: $O(n + m + k \log k)$ instead of $O(m \cdot (n + m))$ for the naive per-link check.
- Memory: $O(n + m)$.
