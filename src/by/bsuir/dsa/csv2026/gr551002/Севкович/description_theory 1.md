# Successive Shortest Path Algorithm

**Successive Shortest Path (SSP)** is an algorithm for finding a minimum-cost maximum flow in a flow network. It iteratively finds shortest paths from the source $s$ to the sink $t$ in the residual graph and augments flow until the target flow $F$ is reached or no more augmenting paths exist.

### Residual Graph

For each edge $(u, v)$ with capacity $c(u, v)$ and cost $w(u, v)$, two residual edges are created:

* **Forward:** residual capacity $c(u, v) - f(u, v)$, cost $w(u, v)$.
* **Reverse:** residual capacity $f(u, v)$, cost $-w(u, v)$.

Reverse edges allow previously sent flow to be rerouted if doing so leads to a lower-cost solution.

### Johnson's Potentials

Since reverse edges can have negative costs, standard Dijkstra's algorithm cannot be applied directly. To solve this, vertex potentials $\pi[v]$ are used.

The reduced cost of an edge is calculated as follows:

$$w_{\pi}(u, v) = w(u, v) + \pi[u] - \pi[v]$$

Initially, all potentials are set to $0$ if the original edge costs are non-negative (if negative initial costs are present, a preliminary Bellman–Ford pass or node-balance handling is required). After each run of Dijkstra's algorithm, the potentials of all reachable vertices are updated:

$$\pi[v] \leftarrow \pi[v] + \mathrm{dist}[v]$$

This keeps the reduced costs of all residual edges non-negative, allowing Dijkstra's algorithm to continue working correctly.

### Main Algorithm

1. Initialize $\mathrm{flow} = 0$, $\mathrm{cost} = 0$, and potentials $\pi[v] = 0$ for all vertices.
2. While $\mathrm{flow} < F$:
* Run Dijkstra's algorithm from $s$ to $t$ along residual edges with positive capacity, using reduced costs $w_{\pi}(u, v)$.
* If vertex $t$ is unreachable, terminate the algorithm.
* Update the potentials of all reachable vertices: $\pi[v] \leftarrow \pi[v] + \mathrm{dist}[v]$.
* Reconstruct the shortest path $P$ from $s$ to $t$.
* Find the maximum allowed flow augmentation:
$$\delta = \min\!\Big(F - \mathrm{flow},\; \min_{e \in P} \mathrm{capacity}(e)\Big)$$


* Decrease the residual capacities of the forward edges on path $P$ by $\delta$, and increase the residual capacities of the reverse edges by $\delta$.
* Increase the total flow by $\delta$, and the total cost by $\delta \cdot \pi[t]$ (assuming potentials are updated correctly and $\pi[s] = 0$).



If the target flow $F$ is unreachable, the algorithm returns the maximum possible flow at minimum cost.

### Complexity

Let $K$ be the number of flow augmentation iterations, $V$ be the number of vertices, and $E$ be the number of edges.

When using a binary heap, the time complexity is:

$$O(K \cdot E \cdot \log V)$$

With integer capacities, each iteration increases the flow by at least $1$, so $K \le F$. Therefore, the upper bound on time complexity is:

$$O(F \cdot E \cdot \log V)$$

Space complexity:

$$O(V + E)$$