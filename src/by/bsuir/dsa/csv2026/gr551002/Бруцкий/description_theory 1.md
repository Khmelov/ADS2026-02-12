## Brief Theory

### Mathematical Model

Let $f(T)$ be the total cost with timeout $T$. For each request $i$, the cost is defined by a piecewise-linear function:

$$
c_i(T) =
\begin{cases}
A_i, & \text{if } A_i \le T \\
T + P, & \text{if } A_i > T
\end{cases}
$$

Then $f(T) = \sum_{i=1}^{N} c_i(T)$.

### Key Invariant: Monotonicity Between Breakpoints

Consider how $f(T)$ changes when $T$ increases by $1$ on an interval between two adjacent values in the sorted array $A$. Let after sorting $A_1 \le A_2 \le \dots \le A_N$, and we are at a point $T$ such that $A_k < T < T+1 < A_{k+1}$ for some $k$.

* For all requests with $A_i \le T$ (there are $k$ of them): the cost $c_i = A_i$ **does not change** when $T$ increases.
* For all requests with $A_i > T$ (there are $N - k$ of them): the cost $c_i = T + P$ **increases by $1$**.

Therefore:

$$
f(T+1) - f(T) = N - k > 0
$$

**Conclusion:** On any interval $(A_k, A_{k+1})$, the function  $f(T)$ is strictly increasing.

### Where to Search for the Global Minimum

From the strict monotonicity on intervals between adjacent values $A_i$, it follows that the global minimum of $f(T)$ can be achieved **only** at points:

1. $T = 0$ — the beginning of the domain;
2. $T = A_i$ for some $i$ — breakpoints where the function can "break" the growth (transition from decreasing to increasing).

Any value $T \in (A_i, A_{i+1})$ will give strictly greater costs than $T = A_i$, so checking intermediate points is pointless.

### Algorithm

1. **Sorting:** Sort the array $A$ in non-decreasing order in $O(N \log N)$.
2. **Prefix sums:** Build a prefix sum array $S$, where $S[k] = \sum_{i=1}^{k} A_i$, in $O(N)$. This allows computing the sum of elements not exceeding $T$ in $O(1)$.
3. **Candidate enumeration:** Check $T = 0$ and all unique values $T = A_i$. For each candidate $T$:
   * Find the number of elements $k$ not exceeding $T$ via binary search (upper bound) in $O(\log N)$.
   * Compute $f(T) = S[k] + (N - k) \cdot (T + P)$ in $O(1)$.
4. **Select answer:** Find the minimum $T$ with the minimum cost $f(T)$. In case of equal costs, choose the smaller $T$.

### Complexity Analysis

* **Time:** $O(N \log N)$ — sorting dominates. Enumerating $N$ candidates with binary search gives an additional $O(N \log N)$.
* **Space:** $O(N)$ — for storing the sorted array and prefix sums.