The solution uses Dijkstra's algorithm on a graph of states rather than just on routers.

### States

A state is a pair $(u, k)$: node $u$ ($1 \le u \le N$) and number of spent labels $k$ ($0 \le k \le K$). One `dist[u]` per node is not enough: a faster path may spend labels needed later. In Example 1 ($K = 1$), reaching node $2$ in $3$ ms spends the label and leads to $43$ ms in total, while reaching it in $10$ ms keeps the label and gives $14$ ms.
For channel $i$ ($u_i$, $v_i$, latency $t_i$, type $\mathrm{type}_i$) in both directions from layer $k$ there is a transition to layer $k' = k + \mathrm{type}_i$ of weight $t_i$, if $k' \le K$. Type $0$ keeps the layer, type $1$ increases it by $1$, and at $k = K$ tunnels are unavailable. Weights satisfy $t_i \ge 1 \ge 0$, so Dijkstra applies. Paths from $(S, 0)$ to $(T, k)$ are routes from $S$ to $T$ spending exactly $k$ labels. Spending **at most $K$** labels is allowed, not exactly $K$, so the answer is the minimum over layers:

$$
\min_{0 \le k \le K} L(T, k)
$$

where $L(s)$ is the true shortest distance from the start to state $s$. If it is infinite everywhere, print `-1` (even if the network is physically connected); when $S = T$ it gives $0$.

### Invariant and Correctness

Let $d(s)$ be current `dist` of state $s$, and `done` flag processed states.

**Invariant:** $d(s) \ge L(s)$ always (only real path lengths or `INF` are written); `done` is set at most once, and at that moment $d(s) = L(s)$.

*Induction proof.* Base: start with $d = 0$, no shorter paths at weights $\ge 0$. Step: we mark $y$ extracted from the heap as minimum among unmarked states. On a shortest path to $y$ let $z$ be its first unmarked state and $x$ its predecessor. State $x$ is marked ($d(x) = L(x)$), and relaxation from it into $z$ of weight $w(x, z)$ was done earlier. Since $y$ was chosen as minimum among unmarked states and weights on the remaining path from $z$ to $y$ are nonnegative:

$$
d(y) \le d(z) \le L(x) + w(x, z) = L(z) \le L(y)
$$

Together with $d(y) \ge L(y)$ this gives $d(y) = L(y)$. For negative weights $L(z) \le L(y)$ could break. Hence every state is marked exactly once and its edges expanded at most once.

### Lazy Heap, Time and Memory

When `dist` improves we do not delete old pairs from the heap (slow), but insert a new pair `(distance, id)` — a **lazy heap**. On extraction we skip entries with `done[id] == true`: checking the flag costs $O(1)$ and prevents expanding already closed states twice. The best pair comes out first, because when improving from $20$ to $15$ the smaller key $15$ is already in the heap and is extracted before $20$.

We get $|V'| = N(K + 1)$ vertices and $|E'| \le 2M(K + 1)$ transitions (two directions per layer, no more for type $1$). Time with a binary heap is

$$
O\big((K + 1)(N + M)\log\big((K + 1)N\big)\big)
$$

Without the heap, the $O(|V'|^2)$ array-scan variant (good for dense graphs in Dijkstra theory) risks TLE: although $M \le 3000$ (sparse graph), $|V'| \le 2500 \cdot 51 = 127\,500$, and $|V'|^2 \approx 1.6 \cdot 10^{10}$ under a $2$ s limit. With the heap there are at most $|E'| \le 306\,000$ transitions. Memory: arrays `dist` and `done` take $O\big(N(K + 1)\big)$ (about $1$ MB for `long`), the original graph in one adjacency list ($2M$ records) takes $O(N + M)$ without $K + 1$ copies of edges across layers. Each state is expanded once (`done`), so at most $1 + |E'|$ pairs are pushed into the heap in total, bounding its memory by $O\big(M(K + 1)\big)$ too — everything easily fits in $256$ MB. Store sums up to $2.5 \cdot 10^{12}$ in `long` / `long long` (`int` is too small); state indices fit into `int`.