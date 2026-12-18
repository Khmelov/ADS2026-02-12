## Brief Theory and Editorial

### Mathematical Model
The microservice cluster is modeled as a weighted directed graph $G = (V, E)$, where:
* vertices $V$ ($|V| = N$) represent services with weights $T_v > 0$;
* directed edges $(u, v) \in E$ ($|E| = M$) represent dependencies `u -> v`.

A valid startup schedule exists if and only if $G$ is a **Directed Acyclic Graph (DAG)**.

### Algorithm (Kahn's Algorithm + DAG Dynamic Programming)
1. **Indexing:** map each service name to an integer ID from $0$ to $N - 1$ using a hash map (`HashMap`), keeping an array of names for reverse lookup.
2. **In-degrees and Min-Heap:** compute `inDegree[v]` for each vertex $v$. Push all vertices with `inDegree[v] == 0` into a `PriorityQueue` ordered lexicographically by service name.
3. **Completion Time DP (Critical Path):** maintain `finishTime[v]`, the earliest timestamp at which service $v$ completes initialization. Initialize `finishTime[v] = T[v]` for vertices with `inDegree[v] == 0`, and $0$ otherwise.
4. **Main Loop:** repeatedly extract the lexicographically smallest ready service $u$ from the min-heap, append it to the result order, and increment `processed`. For every outgoing edge $(u, v)$:
   * relax the completion time: `finishTime[v] = max(finishTime[v], finishTime[u] + T[v])`;
   * decrement `inDegree[v]`; if `inDegree[v] == 0`, insert $v$ into the min-heap.
5. **Cycle Check:** if `processed < N` after the queue empties, at least one vertex could never reach zero in-degree, proving the presence of a cycle (`CYCLE_DETECTED`). Otherwise, the minimum total deployment time is the maximum value across all `finishTime[v]`.

*Practical rule:* a dependency chain of $10^5$ services each taking $10^9$ ms can sum up to $10^{14}$ ms, exceeding the 32-bit signed integer range (`int`). Thus, `finishTime` and the final answer must use a 64-bit integer type (`long` in Java / `long long` in C++).

### Complexity Analysis
* **Time:** building the hash map and adjacency lists takes $O(N + M)$. Each vertex is inserted into and extracted from the `PriorityQueue` at most once ($O(\log N)$ per operation), and each edge is relaxed once. Total time complexity: $O((N + M) \log N)$.
* **Space:** storing service names, adjacency lists, `inDegree`, and `finishTime` arrays takes $O(N + M)$ memory.