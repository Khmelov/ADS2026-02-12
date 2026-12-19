A building is on fire. Rooms can be treated as the vertices of a graph, corridors as its edges, and the time needed to pass a corridor as the weight of an edge. The fire spreads along all paths at once, so it reaches a room by the fastest one. This means we need to find shortest distances.

### Dijkstra's Algorithm

**Definition.** The *distance* $d_v$ is the minimum sum of edge weights over all paths from the starting vertex $s$ to the vertex $v$.

Initially $d_s = 0$, and $d_v = \infty$ for all other vertices. At each step, we pick the unprocessed vertex $v$ with the minimum $d_v$ and improve the distances to its neighbors:

$$
d_u = \min(d_u,\ d_v + w_{vu})
$$

Since the weights are positive, the value of $d_v$ is already final at this moment. With a priority queue, the algorithm runs in $O((n + m) \log n)$.

### Multiple Sources

If there are several fire sources, all of them are assigned distance $0$. A single run finds the time $f_v$ when the fire reaches room $v$.

### Reverse Search

Let $L_v$ be the latest moment at which you can be in room $v$ and still escape. For an exit $x$ it is $L_x = f_x - 1$, and for the other rooms

$$
L_v = \min\left(f_v - 1,\ \max_{(v, u) \in E} (L_u - w_{vu})\right)
$$

These values are also found with Dijkstra's algorithm, started from all exits, except that the vertex with the **maximum** $L_v$ is processed first.

The answer is $L_s$. If $L_s < 0$, you cannot escape, and if $L_s = \infty$, you can wait arbitrarily long.