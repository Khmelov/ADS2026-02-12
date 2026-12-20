# Editorial: Latency Percentile Calculation on Arbitrary SLA Windows

## 1. Problem Reduction

Each query $(L, R, P)$ immediately reduces to the classic problem of finding the $k$**-th order statistic** on a static subarray $[L, R]$:

$$
m = R - L + 1, \qquad k = \left\lfloor \frac{P \cdot m + 99}{100} \right\rfloor.
$$

Since the array $a_1, \dots, a_N$ is immutable across queries, we can preprocess the data to answer each query in $O(\log N)$ time.

## 2. Coordinate Compression

Latency values lie in the range $0 \le a_i \le 10^9$, making it impossible to build a segment tree directly over the raw value domain due to memory limits. However, the array contains at most $M \le N \le 2 \cdot 10^5$ distinct values.

1. Copy array $a$, sort it, and remove duplicates to obtain a strictly increasing array of unique values $U[0 \dots M-1]$.

2. Map each original value $a_i$ to its compressed index (rank) $c_i \in [0, M-1]$ using binary search on $U$.

Because the mapping $a_i \mapsto c_i$ is strictly monotonic, the $k$-th order statistic among compressed indices on $[L, R]$ uniquely corresponds to the original answer $U[idx]$.

## 3. Persistent Segment Tree and Invariant

We build a segment tree over the **compressed value domain** $[0, M-1]$. Each node stores a counter `count` — the total number of elements falling into its value range $[vl, vr]$.

If queries were always asked over prefixes $[1, R]$, a single frequency segment tree would suffice. To answer queries on an arbitrary segment $[L, R]$, we preserve the history of updates by building $N + 1$ **versions** with roots `root[0], root[1], ..., root[N]`:

* **Base (`root[0]`):** an empty segment tree where all counters are $0$.

* **Transition (`root[i]` from `root[i - 1]`):** insert element $c_i$ (increment the counter at leaf $c_i$ by $1$). Instead of cloning the entire tree, we allocate new nodes only along the path from the root to leaf $c_i$ (**path copying**). All other subtrees are shared by reference with version `root[i - 1]`.

**Key Invariant:**
For any node covering the compressed value range $[vl, vr]$, version `root[i]` stores the exact number of elements in the prefix $c[1 \dots i]$ whose values lie in $[vl, vr]$.