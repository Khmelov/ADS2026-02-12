# Theory: Callback Budget and DSP Graph Degradation

## 1. Critical Path in a DAG

### Definition

A directed acyclic graph (DAG) is a graph with no directed cycles. Every DAG has a **topological order** — a linear order of vertices such that for every edge $u \to v$, vertex $u$ comes before $v$.

The **critical path** in a DAG with vertex weights $w_v$ is the maximum sum of weights over all directed paths:

$$
\mathrm{CP} = \max_{\text{path } v_0 \to \dots \to v_r} \sum_{j=0}^{r} w_{v_j}.
$$

### DP over Topological Order

Let $\mathrm{dp}[v]$ be the maximum sum of weights on a path ending at $v$. Then

$$
\mathrm{dp}[v] = w_v + \max_{u \to v} \mathrm{dp}[u],
$$

where the maximum over an empty set is $0$. The answer is

$$
\mathrm{CP} = \max_{v} \mathrm{dp}[v].
$$

Correctness follows because any path ending at $v$ is obtained from a path ending at some predecessor $u$ with edge $u \to v$ by appending $v$. The topological order ensures all predecessors are processed before $v$.

### Topological Sort via Kahn's Algorithm

Kahn's algorithm:

1. Compute in-degrees $\mathrm{deg}[v]$.
2. Push all vertices with $\mathrm{deg}[v] = 0$ into a queue.
3. While the queue is non-empty: pop $u$, append it to the order, for each edge $u \to v$ decrement $\mathrm{deg}[v]$; if $\mathrm{deg}[v] = 0$, push $v$.

Complexity: $O(N + M)$. If fewer than $N$ vertices are processed, the graph contains a cycle (guaranteed not to happen in our problem).

### Complexity of Critical Path Computation

$O(N + M)$ — one pass over vertices and edges after topological sorting.

---

## 2. Monotonicity and Binary Search on the Answer

### Idea

Let $f(P)$ be the predicate "there exists a feasible choice $x$ under penalty limit $P$". If $f(P)$ is true, then $f(P')$ is true for any $P' \ge P$: the same choice $x$ satisfies the larger limit. Hence $f$ is monotone, and the minimum $P$ with $f(P) = \text{true}$ can be found by binary search.

### Binary Search Bounds

- Lower bound: $P = 0$.
- Upper bound: $P_{\max} = \max_i s_i \cdot k_i^2$. At $P = P_{\max}$, every node can be simplified by the maximum number of steps $k_i$, giving the minimum possible times $\mathrm{time}_i(k_i)$. If the critical path still exceeds $B$, no feasible choice exists (but the input guarantees one exists). Hence $P_{\max}$ is a valid upper bound.

With $s_i \le 10^6$ and $k_i \le 100$, we have $P_{\max} \le 10^{10}$, so binary search performs at most $\lceil \log_2(10^{10}) \rceil \approx 34$ iterations.

### Correctness of Binary Search

Standard invariant: at each step $f(\mathrm{low}) = \text{false}$ (or $\mathrm{low} = 0$ and the answer may be $0$), $f(\mathrm{high}) = \text{true}$. After termination, $\mathrm{high}$ is the minimum $P$ with $f(P) = \text{true}$.

---

## 3. Locality of the Penalty Constraint

### Key Observation

The constraint $\mathrm{penalty}_i(x_i) \le P$ applies to **each node independently**. This means that for a fixed $P$, the choice of $x_i$ at node $i$ does not affect the penalty-feasibility of $x_j$ at node $j$.

### Optimal Choice of $x_i$ for a Fixed $P$

For each node $i$, consider the set of feasible steps:

$$
X_i(P) = \{ x \in \{0, 1, \dots, k_i\} : s_i \cdot x^2 \le P \}.
$$

This set is an interval $[0, x_i^{\max}]$, where

$$
x_i^{\max} = \min\left(k_i, \left\lfloor \sqrt{\frac{P}{s_i}} \right\rfloor\right)
$$

for $s_i > 0$, and $x_i^{\max} = k_i$ for $s_i = 0$.

### Why the Maximum $x_i$ Is Optimal

The function $\mathrm{time}_i(x) = \max(1, t_i - x \cdot d_i)$ is **non-increasing** in $x$: as $x$ grows, the time only decreases or hits $1$. The function $\mathrm{penalty}_i(x) = s_i \cdot x^2$ is **non-decreasing** in $x$, but the constraint $\mathrm{penalty}_i(x) \le P$ is already satisfied for $x_i^{\max}$, and hence for any smaller $x$.

Therefore, choosing $x_i = x_i^{\max}$ gives the **minimum possible time** of node $i$ among all $P$-feasible options. Decreasing the time of any node cannot increase the critical path (all weights only decrease or stay the same). Hence, if there exists any $P$-feasible choice that fits into $B$, then the choice with $x_i = x_i^{\max}$ for all $i$ also fits into $B$.

### Feasibility Check Algorithm for a Fixed $P$

1. For each $i$, compute $x_i = x_i^{\max}(P)$.
2. Compute $\mathrm{time}_i = \max(1, t_i - x_i \cdot d_i)$.
3. Find the critical path in the DAG with weights $\mathrm{time}_i$ in $O(N + M)$.
4. Return $\mathrm{CP} \le B$.

Check complexity: $O(N \log k_i + N + M)$, where $\log k_i \le 7$ for $k_i \le 100$.

---

## 4. Computing $x_i^{\max}$ Without Overflows

### Formula

For $s_i > 0$:

$$
x_i^{\max} = \min\left(k_i, \left\lfloor \sqrt{\frac{P}{s_i}} \right\rfloor\right).
$$

### Binary Search on $x$

Instead of computing a square root (which may lose precision on large numbers), we can find $x_i^{\max}$ by binary search on $x \in [0, k_i]$:

- the check $s_i \cdot x^2 \le P$ is performed without overflow by comparing $x^2 \le \lfloor P / s_i \rfloor$ (for $s_i > 0$);
- since $k_i \le 100$, binary search takes at most $7$ steps.

### Overflow-Free Check

With $s_i \le 10^6$ and $x \le 100$, the product $s_i \cdot x^2 \le 10^{10}$, which is safe for `long long` (max $\approx 9.2 \cdot 10^{18}$). Nevertheless, for general robustness one can use the comparison

$$
x \le \left\lfloor \sqrt{P / s_i} \right\rfloor
$$

or the check $s_i \cdot x \le P / x$ for $x > 0$.

---

## 5. Why the Problem Is Not NP-Hard in This Formulation

### Comparison with a Global Constraint

If the constraint were **global**:

$$
\sum_{i=0}^{N-1} s_i \cdot x_i^2 \le P,
$$

then the feasibility check for a fixed $P$ would become a knapsack problem with a critical path constraint, which is NP-hard in general.

### Locality Removes NP-Hardness

In our formulation, the constraint $\mathrm{penalty}_i(x_i) \le P$ is **local**, so the choices of $x_i$ at different nodes are independent with respect to the penalty. The only coupling between nodes is through the critical path, but it is monotone in the times: decreasing the time of any node cannot worsen the critical path. Hence the greedy choice $x_i = x_i^{\max}$ is optimal, and the check becomes polynomial.

### Final Complexity

$$
O\left((N \log k_i + N + M) \cdot \log P_{\max}\right),
$$

which for $N \le 2000$, $M \le 5000$, $k_i \le 100$, $P_{\max} \le 10^{10}$ gives roughly $34 \cdot (2000 \cdot 7 + 2000 + 5000) \approx 7 \cdot 10^5$ operations — well within $2$ seconds.

---

## 6. Relation to the Birthday Paradox (Optional)

If we used hashing to detect collisions, we would need a modulus of order $10 \cdot n^2$, where $n$ is the number of stored hashes. This follows from the birthday paradox: the collision probability among $n$ random values from $[0, m)$ is

$$
1 - \prod_{k=0}^{n-1} \left(1 - \frac{k}{m}\right) \approx 1 - e^{-n^2/(2m)},
$$

which reaches $1/2$ at $m \approx n^2 / (2 \ln 2) \approx 0.72 \cdot n^2$. Hashing is not used in our problem, but this estimate is useful for understanding why a "safe modulus" is of order $10 \cdot n^2$.