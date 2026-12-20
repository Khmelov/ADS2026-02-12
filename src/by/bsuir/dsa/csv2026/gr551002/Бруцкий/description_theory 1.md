## Brief Theory

### Model

Let $f(T)$ be the total cost with timeout $T$. For each request $i$, the cost is defined as:

$$
c_i(T) = 
\begin{cases} 
A_i, & \text{if } A_i \le T \\
T + P, & \text{if } A_i > T 
\end{cases}
$$

Then $f(T) = \sum_{i=1}^{N} c_i(T)$.

### Key Invariant

Consider how $f(T)$ changes when $T$ increases by $1$ on an interval between two adjacent values in the sorted array $A$. Let $A_k < T < T+1 < A_{k+1}$.

- For all requests with $A_i \le T$ (there are $k$ of them): the cost $c_i = A_i$ does not change.
- For all requests with $A_i > T$ (there are $N - k$ of them): the cost $c_i = T + P$ increases by $1$.

Therefore:
$$
f(T+1) - f(T) = N - k > 0
$$

**Conclusion:** On any interval between adjacent values in $A$, the function $f(T)$ is strictly increasing.

### Where to Search for the Minimum

From the monotonicity, it follows that the global minimum of $f(T)$ is achieved either:
1. At the point $T = 0$ (the beginning of the domain), or
2. At one of the points $T = A_i$ (interval boundaries where the function can "break" the growth).

Any value $T$ between $A_i$ and $A_{i+1}$ will be worse than $T = A_i$, so checking intermediate points is pointless.

### Algorithm

1. **Sorting:** Sort the array $A$ in $O(N \log N)$.
2. **Prefix sums:** Build a prefix sum array $S$, where $S[k] = \sum_{i=1}^{k} A_i$, in $O(N)$.
3. **Candidate enumeration:** Check $T = 0$ and all unique values $T = A_i$. For each $T$:
   - Find the number of elements $k \le T$ via binary search in $O(\log N)$.
   - Compute $f(T) = S[k] + (N - k) \cdot (T + P)$ in $O(1)$.
4. **Select answer:** Find the minimum $T$ with the minimum cost $f(T)$.

### Complexity Analysis

- **Time:** $O(N \log N)$ — sorting dominates. Enumerating $N$ candidates with binary search gives $O(N \log N)$.
- **Memory:** $O(N)$ — for storing the sorted array and prefix sums.