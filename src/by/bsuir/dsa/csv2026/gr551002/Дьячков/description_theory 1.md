---
title: Minimum Spanning Tree
weight: 2
authors:
- Aleksei Dyachkov
created: 2026
---

Let $G = (V, E)$ be an undirected weighted graph with edge weights $w(e)$. A **spanning tree** is a connected acyclic subgraph that contains all vertices. It always has exactly $N - 1$ edges. A **minimum spanning tree** (MST) is a spanning tree with the minimum total edge weight.

If the graph is disconnected, no spanning tree exists — this is the `-1` case in the problem.

## Disjoint Set Union (DSU)

To quickly check whether two vertices belong to the same connected component, we use a DSU with two operations:

* `find(x)` — return the representative of the set containing $x$;
* `union(a, b)` — merge the sets of $a$ and $b$.

With path compression and union by size, both operations run in $O(\alpha(N))$, where $\alpha$ is the inverse Ackermann function (effectively a constant).

## Kruskal's algorithm

1. Sort the edges by weight in ascending order.
2. For each edge $(u, v, w)$ check whether $u$ and $v$ lie in different components.
3. If so, add the edge to the answer and merge the components.
4. If exactly $N - 1$ edges were added, the answer is found; otherwise the graph is disconnected.

Correctness follows from the **cut property**: the lightest edge crossing any cut of the graph belongs to some MST. The edge chosen by Kruskal is always such an edge for the cut "component of $u$ — all other vertices".

## Complexity

Sorting takes $O(M \log M)$, and the pass over the edges with DSU takes $O(M \, \alpha(N))$. Overall:

$$
O(M \log M)
$$

Memory is $O(N + M)$.

## Implementation notes

* The total weight can reach $(N - 1) \cdot 10^9 \approx 10^{14}$, so a 64-bit type is required (`long` in Java, `long long` in C++).
* Multiple edges and the order of equal-weight edges do not affect the minimum total.
* Check the number of added edges, not only the total weight.