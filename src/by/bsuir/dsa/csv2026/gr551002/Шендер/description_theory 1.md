## Key Model and Failure of Greedy Approaches

The problem reduces to partitioning a sequence of length $N$ into contiguous subarrays under a step-wise non-linear cost function $\text{pages}(S) = \lceil S / P \rceil$.

Greedy strategies fail to guarantee optimality:
* **Single-page greedy packing ($S \le P$)** fails when merging records into a multi-page batch saves header overhead $H$ (e.g., $[60, 35, 60]$ with $P=100, H=10, L=200$: $2$ pages vs. $3$).
* **Buffer-limit greedy packing ($S \le L$)** fails when adding one more record crosses a page boundary multiple of $P$ and wastes almost an entire page (e.g., $[70, 20, 70, 20]$ with $P=100, H=10, L=200$: $2$ pages vs. $3$).

## DP State, Invariant, and Transition

Define a 1D dynamic programming array $\text{dp}[0 \dots N]$, where $\text{dp}[i]$ is the minimum total number of physical pages required to write the first $i$ log records ($a_1, \dots, a_i$).

* **Base case:** $\text{dp}[0] = 0$ (an empty prefix requires zero pages); for all $i \ge 1$, initialize $\text{dp}[i] = +\infty$.
* **Invariant:** When computing $\text{dp}[i]$, all values $\text{dp}[0], \dots, \text{dp}[i-1]$ are already globally optimal. The problem exhibits optimal substructure because the page cost of the final batch $[j+1 \dots i]$ depends solely on the sum of payload sizes within that range and does not affect the optimal cost of the prefix $[1 \dots j]$.
* **Transition:** Iterate $j$ backwards from $i - 1$ down to $0$, maintaining the running payload sum $\text{sum} = \sum_{k=j+1}^{i} a_k$. As soon as $H + \text{sum} > L$, break out of the inner loop (since all $a_k > 0$, decreasing $j$ further only increases the sum):
  $$\text{dp}[i] = \min_{\substack{0 \le j < i \\ H + \sum_{k=j+1}^{i} a_k \le L}} \left( \text{dp}[j] + \left\lceil \frac{H + \sum_{k=j+1}^{i} a_k}{P} \right\rceil \right)$$
* **Integer ceiling division:** For positive integers $S$ and $P$, compute $\lceil S / P \rceil = \lfloor (S + P - 1) / P \rfloor$.
* **Infeasibility criterion:** If any record satisfies $H + a_i > L$, then $\text{dp}[i] = +\infty$ and the answer is `-1`.

## Complexity and Data Types

* **Time complexity:** $O(N^2)$ in the worst case (when all $N$ records fit within $L$). For $N \le 5000$, at most $\frac{N(N+1)}{2} \approx 1.25 \cdot 10^7$ constant-time operations are executed.
* **Space complexity:** $O(N)$ to store the input array $a$ and the $\text{dp}$ table.
* **Data types:** A batch's raw size $H + \sum a_i$ can reach $10^{12}$, so 64-bit integers (`long`) must be used for prefix sums, limits, and $\text{dp}$ values to prevent 32-bit overflow.