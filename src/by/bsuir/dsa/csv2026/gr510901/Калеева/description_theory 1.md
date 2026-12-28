
# Short Theory

The network is represented as an undirected graph $G=(V,E)$: each vertex represents a server, and each edge represents a bidirectional connection between two servers. Every edge has the same cost of one hop, so Breadth-First Search (BFS) is suitable for finding shortest paths.

The algorithm starts at vertex $S$. Its distance is set to $0$, while the distances to all other vertices are initialized to $-1$, meaning that they have not been visited yet. The starting vertex is placed in a queue.

The algorithm then removes vertices from the queue in insertion order. For every unvisited neighbor of the current vertex, it sets the neighbor's distance to the current distance plus one and adds that neighbor to the queue.

**Invariant:** vertices are removed from the queue in non-decreasing order of their distance from the starting vertex. Therefore, the first time a vertex is visited, the path found to it has the minimum possible number of edges.

When the queue becomes empty, all vertices reachable from $S$ have been processed. If a vertex still has distance $-1$, it is unreachable from the starting vertex.

**Complexity analysis:** each vertex is added to the queue at most once, and each undirected edge is examined from both endpoints. Therefore, the time complexity is $O(N+M)$, and the space complexity for the adjacency list, queue, and distance array is $O(N+M)$.
