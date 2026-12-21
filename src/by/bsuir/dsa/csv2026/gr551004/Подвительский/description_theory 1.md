# Brief Theory: Binary Search on Answer and Discrete-Event Simulation with a Min-Heap

## 1. Core Model

Fix a candidate pool size $R$. Since jobs arrive in non-decreasing timestamp order ($t_1 \le t_2 \le \dots \le t_N$) and are served strictly in FIFO order, the state of the pool is completely captured by the multiset of $R$ runner availability times:

$$F = \{f_1, f_2, \dots, f_R\}, \quad f_j \ge 0.$$

At step $i$, the scheduler only needs the **minimum** value $f_{\min} = \min(F)$:

1. Job $i$ starts at $s_i = \max(t_i, f_{\min})$.
2. If $s_i - t_i > L$, the predicate $\text{canServe}(R)$ immediately returns `false`.
3. Otherwise, $f_{\min}$ is replaced with the new finish time $s_i + d_i$.

This "peek minimum and replace root" operation is supported in optimal time by a **binary min-heap** of size $R$: reading `heap[0]` takes $O(1)$, and replacing the root with a `siftDown` takes $O(\log R)$.

On each iteration of the simulation loop, the algorithm inspects the root `heap[0]`, which always holds the earliest runner availability time ($f_{\min}$):

- **Compute start and wait times:** job $i$ cannot begin before its arrival or before that runner becomes free, so $s_i = \max(t_i, \text{heap}[0])$ and its queue wait time is $w_i = s_i - t_i$.
- **Check the SLA:** if $w_i > L$, a pool of size $R$ violates the deadline—the simulation exits early with `false`, and binary search moves to larger values of $R$.
- **Update the heap:** if $w_i \le L$, that runner is booked until $s_i + d_i$. We overwrite the root with `heap[0] = s_i + d_i` and call `siftDown(0)` to restore the min-heap invariant.

## 2. Monotonicity and Binary Search

To justify binary search over $R$, we prove that $\text{canServe}(R)$ is **monotone**:

$$\text{canServe}(R) = \text{true} \implies \text{canServe}(R + 1) = \text{true}.$$

### Proof of Monotonicity

Let system $A$ run with $R$ runners whose sorted finish times are $a_1 \le a_2 \le \dots \le a_R$, and let system $B$ run with $R + 1$ runners whose sorted finish times are $b_1 \le b_2 \le \dots \le b_{R+1}$.

We prove by induction on job index $i$ that after processing the first $i$ jobs, the following invariant holds:

$$b_j \le a_j \quad \text{for all } j \in \{1, \dots, R\}.$$

- **Base case ($i = 0$):** All runners start free at $0$, so $b_j = 0 \le 0 = a_j$ for $1 \le j \le R$.
- **Inductive step ($i - 1 \to i$):** Consider job $i$ with $(t_i, d_i)$. System $A$ replaces $a_1$ with $a'_1 = \max(t_i, a_1) + d_i$, while system $B$ replaces $b_1$ with $b'_1 = \max(t_i, b_1) + d_i$. By the induction hypothesis $b_1 \le a_1$, which implies:
  1. $s_i^{(B)} = \max(t_i, b_1) \le \max(t_i, a_1) = s_i^{(A)}$, so **wait time satisfies $w_i^{(B)} \le w_i^{(A)}$**;
  2. $b'_1 \le a'_1$.

  Comparing the $R$-element multisets $(b_2, \dots, b_R, b'_1)$ and $(a_2, \dots, a_R, a'_1)$, every paired element satisfies $\le$, and sorting both multisets preserves this elementwise inequality. Including the extra element $b_{R+1}$ in system $B$ can only keep or decrease the smallest $R$ order statistics: $b^{\text{new}}_j \le a^{\text{new}}_j$ for all $1 \le j \le R$.

Thus adding a runner can never increase any job's wait time. The search space $R \in [1, \min(N, M)]$ splits cleanly into two contiguous regions where the predicate flips from `false` to `true` at most once:

- for all $R < R^*$, $\text{canServe}(R) = \text{false}$ (the queue violates the SLA);
- for all $R \ge R^*$, $\text{canServe}(R) = \text{true}$ (every job meets the SLA).

Binary search locates the leftmost valid boundary $R^*$: whenever $\text{canServe}(\text{mid}) = \text{true}$, we record `mid` as the best candidate so far and search smaller pool sizes (`hi = mid - 1`); otherwise, we discard the left half (`lo = mid + 1`).

### Search Bounds

- **Lower bound:** $\text{lo} = 1$, since at least one job requires at least one runner.
- **Upper bound:** $\text{hi} = \min(N, M)$. More than $N$ runners are never needed: with $R = N$, every job starts immediately upon arrival ($w_i = 0 \le L$). Capping at $\min(N, M)$ ensures the binary search and heap allocation never depend on huge $M$ values (up to $10^9$).

If $\text{canServe}(\min(N, M))$ is false (possible only when $M < N$), the answer is `IMPOSSIBLE`.

## 3. Complexity Analysis

- **Time complexity:** Binary search performs at most $\lceil \log_2(\min(N, M)) \rceil + 1 \le 17$ calls to `canServe`. Each call scans $N$ jobs, executing one `siftDown` of depth $\le \log_2 R \le \log_2 N$ per job:
  $$O(N \log(\min(N, M)) \cdot \log N) \subseteq O(N \log^2 N).$$
  For $N = 50\,000$, this is roughly $10^7$ primitive operations (under $0.1$ s in Java), compared to $O(N^2 \log N)$ for linear probing.
- **Space complexity:** Input arrays of size $N$ plus a heap array of size $R \le \min(N, M)$:
  $$O(N) \text{ total space and } O(\min(N, M)) \text{ auxiliary heap space.}$$

## 4. Common Implementation Pitfalls

1. **32-bit `int` overflow.** When $t_i, d_i \sim 10^9$, cumulative finish times $s_i + d_i$ exceed $2^{31} - 1 \approx 2.14 \cdot 10^9$. Overflowing into negative values corrupts both heap ordering and the `start - arrival <= L` check. Always use 64-bit `long`.
2. **Using `hi = M` without `min(N, M)`.** If $M = 10^9$ and $N = 5$, allocating a heap of size $M$ causes `OutOfMemoryError`. Capping `hi = min(N, M)` keeps memory strictly $O(N)$.
3. **Strict `<` instead of `<=` on boundaries.** When $w_i = L$ or when a runner frees at the exact arrival time ($f_{\min} = t_i$), the SLA is **satisfied**.
