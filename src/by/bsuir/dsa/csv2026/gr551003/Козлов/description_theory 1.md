## Brief Theory and Solution Analysis

### 1. Algorithmic Model and Monotonicity
Define a boolean predicate $P(i)$ for each build $i \in [1, N]$:
$$P(i) = \begin{cases} \text{true}, & \text{if } R_i < T \\ \text{false}, & \text{if } R_i \ge T \end{cases}$$

Since the input array is sorted in non-increasing order ($R_1 \ge R_2 \ge \dots \ge R_N$), the sequence of predicate values $P(1), P(2), \dots, P(N)$ is monotonic: all $\text{false}$ values appear first, followed exclusively by $\text{true}$ values starting from some index $k$:
$$\underbrace{\text{false}, \text{false}, \dots, \text{false}}_{\text{Builds meeting SLA}}, \underbrace{\text{true}, \text{true}, \dots, \text{true}}_{\text{Degradation } (R_i < T)}$$

The problem reduces to finding the leftmost index where $P(i)$ evaluates to $\text{true}$ (equivalent to `upper_bound` on a non-increasing sequence).

### 2. Binary Search Invariant
We maintain two sentinel boundaries to naturally handle the case where no regression exists:
* Initialize the left boundary $L = 0$ (where $P(L)$ is assumed $\text{false}$) and the right boundary $R = N + 1$ (where $P(R)$ is assumed $\text{true}$).
* **Loop Invariant:** At the start of every iteration, $P(L) = \text{false}$ and $P(R) = \text{true}$.
* While $R - L > 1$:
  1. Compute the midpoint $M = L + \lfloor \frac{R - L}{2} \rfloor$ to prevent integer overflow.
  2. If $R_M < T$ ($P(M) = \text{true}$), narrow the search to the left half by setting $R = M$.
  3. Otherwise ($P(M) = \text{false}$), set $L = M$.

When the loop terminates, $R = L + 1$, and $R$ points to the first index satisfying $R_i < T$. If $R = N + 1$, no element satisfies the condition, so the answer is `-1`.

### 3. Complexity and Data Types
* **Time Complexity:** $\mathcal{O}(\log N)$ queries after $\mathcal{O}(N)$ input reading. For $N = 2 \cdot 10^5$, at most $\lceil \log_2(2 \cdot 10^5) \rceil = 18$ checks are needed.
* **Space Complexity:** $\mathcal{O}(N)$ to store the measurements in memory for random access.
* **Data Types:** Because $T$ and $R_i$ can be up to $10^{12}$, a 32-bit signed integer (`int`, max $\approx 2.14 \cdot 10^9$) will overflow. A 64-bit integer type (`long` in Java / `long long` in C++) is mandatory.