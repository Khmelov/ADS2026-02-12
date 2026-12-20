## Theory Overview

The problem reduces to finding a shortest path in a weighted graph where up to $K$ edges can be traversed for free. Standard Dijkstra's algorithm cannot be applied directly because deciding which edges to neutralize depends on the entire path globally (greedily zeroing out the first expensive edges encountered is suboptimal).

### State-Space Expansion (Layered Graph)
Since $K$ is small ($K \le 10$), we can represent the drone's state as a pair $(v, j)$, where $v \in [1, N]$ is the current intersection and $j \in [0, K]$ is the number of overdrive modules **already used**.

For every undirected edge $(u, v)$ with weight $w$, there are two transitions from state $(u, j)$:
1. **Standard flight** (without using a module): transition to $(v, j)$ with edge weight $w$.
2. **Overdrive flight** (if $j < K$): transition to $(v, j + 1)$ with edge weight $0$.

This transforms the original graph into a layered graph with $(K + 1)$ layers, $N \cdot (K + 1)$ vertices, and at most $2M \cdot (K + 1)$ directed edges with non-negative weights. Running **Dijkstra's algorithm** from the initial state $(1, 0)$ yields the shortest distances $\text{dist}[v][j]$ to all reachable states. The answer is $\min_{0 \le j \le K} \text{dist}[N][j]$.

### Complexity Analysis
* **Time Complexity:** The layered graph has $V' = O(N \cdot K)$ vertices and $E' = O(M \cdot K)$ edges. Dijkstra's algorithm with a binary heap runs in $O((V' + E') \log V') = O((N + M) K \log(NK))$ time. For $N = 5 \cdot 10^4$, $M = 10^5$, and $K = 10$, this performs roughly $2 \cdot 10^7$ basic operations.
* **Space Complexity:** $O(N \cdot K + M)$ to store the adjacency list of the base graph and the 2D distance table `long[N + 1][K + 1]` (64-bit integers are required since total path cost can reach $5 \cdot 10^{13}$).