# Bidirectional Shortest Path Search in a Weighted Directed Graph

## Graph and Weight Model

In city road-network routing problems, intersections are naturally represented as graph vertices numbered from `1` to `N`, and one-way road segments as directed edges `(u -> v)`. In production navigation services, the city map is split into a static layer (road lengths `l`) and a dynamic layer (traffic congestion levels `c`), from which the effective non-negative edge weight is computed at query time:

`w = l * (10 + c)`

where:
- `l` is the length of the road segment in meters (`l >= 1`);
- `c` is the traffic congestion level ranging from `0` to `10`.

To accelerate the search, **Bidirectional Dijkstra's algorithm** is used. It runs two searches toward each other: a forward search starting from warehouse `S` over the original graph, and a backward search starting from customer `T` over the reversed graph (where every one-way edge is inverted as `v -> u`).

## Transitions, Wave Intersection, and Route Reconstruction

The algorithm maintains two sets of structures:
- for the forward search from `S`: distances `distF`, predecessor array `parentF`, and priority queue `pqF` (`distF[S] = 0`);
- for the backward search from `T`: distances `distB`, predecessor array `parentB`, and priority queue `pqB` (`distB[T] = 0`).

At each step, the queue with the smaller minimum distance at its top is chosen (`minF <= minB`), vertex `u` is extracted, and all outgoing edges `u -> v` of weight `w` are relaxed:

1. **Relaxation and updating the predecessor:** if `distF[u] + w < distF[v]`, the algorithm updates `distF[v] = distF[u] + w` and `parentF[v] = u`, pushing `(distF[v], v)` into `pqF` (symmetrically for the backward search on the reversed graph).
2. **Recording the meeting vertex:** whenever vertex `v` is already reachable from the opposite search (`distB[v] < INF` during a forward step, or `distF[v] < INF` during a backward step), the total cost of the combined route `distF[v] + distB[v]` is evaluated. If it is strictly less than the current best cost `bestDist`, both `bestDist` and the meeting vertex `bestMeeting = v` are updated.

Once the search finishes, the optimal route is reconstructed in two parts: the first half is traced backwards from `bestMeeting` to `S` using `parentF` and reversed, while the second half is appended forward from `parentB[bestMeeting]` to `T` using `parentB`.

## Stopping Condition and Implementation Details

**Dijkstra's algorithm** is a greedy algorithm for finding shortest paths in a weighted graph without negative-weight edges. In practice, its bidirectional variant cuts the explored search area roughly in half by expanding two smaller frontiers, though it requires a careful termination criterion:

- **Correct stopping condition:** the algorithm must not stop at the very first moment the two frontiers touch, because a cheaper detour through another vertex might still exist. The search terminates safely once the sum of the minimum distances at the tops of both priority queues reaches or exceeds the best path found so far: `minF + minB >= bestDist`.
- **Skipping stale entries:** if the distance `cur.dist` popped from a queue is greater than the current recorded `distF[u]` (or `distB[u]`), the entry is outdated and skipped immediately.
- **Unreachable customer:** if either priority queue becomes empty without finding any valid meeting vertex (`bestMeeting == -1`), no path exists from `S` to `T`, and `-1` is output.
- **Integer overflow:** the maximum path cost can reach around `N * max(w) ≈ 10^5 * 2 * 10^7 = 2 * 10^12`, which exceeds the limits of a 32-bit `int`, so a 64-bit integer type (`long` / `long long`) is used to store distances.

## Complexity Analysis

- **Time:** storing both the forward and reversed graphs as adjacency lists and operating two priority queues yields a worst-case time complexity of `O((N + M) log N)`, while cutting the explored search area roughly in half on real road networks compared to unidirectional Dijkstra. Path reconstruction takes `O(N)`.
- **Space:** the two adjacency lists take `O(N + M)` memory, while the distance arrays, predecessor arrays, and priority queues require `O(N + M)` memory.
