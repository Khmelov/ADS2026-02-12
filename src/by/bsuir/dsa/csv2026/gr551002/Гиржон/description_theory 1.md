# Brief Theory: Strongly Connected Components and Condensation

## Why Simpler Approaches Fail

- **Picking vertices with $\deg^-(v) = 0$:** in a graph with cycles (Example 1), an entire group of mirrors can have no external incoming channels and still contain no vertex with in-degree $0$.
- **Greedy by minimum $c_i$:** a cheap mirror can sit downstream of costlier sources (Example 2), so picking it adds a redundant upload.
- **Reachability from every vertex:** takes $O(N(N + M))$ time and exceeds the limit at $N = 2 \cdot 10^5$.

## Strongly Connected Components and Condensation

Vertices $u$ and $v$ are **strongly connected** (mutually reachable) if $G = (V, E)$ has directed paths $u \leadsto v$ and $v \leadsto u$. This partitions $V$ into **strongly connected components (SCCs)** $V_1, \dots, V_q$: once the release enters any vertex of $V_a$, it reaches all other vertices of $V_a$.

Contracting each component $V_a$ into a super-vertex and keeping edges between distinct components yields the **condensation graph** $G^{\text{SCC}}$, which is always a finite directed acyclic graph (DAG). A component $V_a$ with no incoming edges in $G^{\text{SCC}}$ ($\deg^-_{\text{SCC}}(V_a) = 0$) is called a **source component**.

## Correctness

1. **Necessity:** no path enters a source component from other components, so every source needs at least one seed vertex.
2. **Sufficiency:** walking backwards along edges from any component $V_b$ in a finite DAG must end at some source $V_a$. Since vertices inside each SCC are mutually reachable, one seed per source covers the entire graph.
3. **Optimality:** because $c_i \ge 1$, any extra vertex strictly increases both $K$ and $C$. Hence both minima are achieved simultaneously:

$$K = \bigl|\{a : \deg^-_{\text{SCC}}(V_a) = 0\}\bigr|, \qquad C = \sum_{\deg^-_{\text{SCC}}(V_a) = 0} \min_{v \in V_a} c_v.$$

## Kosaraju's Algorithm

1. **First DFS on $G$:** append vertices to `order` upon exit. **Invariant:** for every condensation edge $V_a \to V_b$, the largest exit time in $V_a$ exceeds that in $V_b$.
2. **Second DFS on the transpose graph $G^T$** (edges reversed: $v \to u$): iterate over `order` backwards so sources appear first. In $G^T$, the current component has no edges to unassigned components, so each traversal isolates one SCC $V_a$ and directly finds $\min_{v \in V_a} c_v$.
3. **Finding sources without storing $G^{\text{SCC}}$:** for each original edge $(u, v)$ with $\text{comp}[u] \ne \text{comp}[v]$, mark $\text{comp}[v]$ as having an external incoming edge. Self-loops ($u = v$) and parallel edges are handled automatically.

In Example 1 ($1 \leftrightarrow 2 \to 3$, $4 \leftrightarrow 5$), the SCCs are $\{1, 2\}$ (min $20$), $\{3\}$ (min $80$), and $\{4, 5\}$ (min $10$). Edge $2 \to 3$ marks $\{3\}$ as a non-source; the remaining sources $\{1, 2\}$ and $\{4, 5\}$ give $K = 2$ and $C = 30$.

At $N = 2 \cdot 10^5$, recursive DFS on a long chain can overflow the call stack, so both passes should be implemented **iteratively** with an explicit stack.

## Complexity

- **Time:** $O(N + M)$ — every vertex and edge is inspected a constant number of times.
- **Memory:** $O(N + M)$ for the forward and transpose graphs.
- **Data types:** the sum $C \le 2 \cdot 10^{14}$ requires a 64-bit integer type.
