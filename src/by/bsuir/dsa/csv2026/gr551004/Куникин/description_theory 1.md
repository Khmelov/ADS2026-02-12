# Short Theory: Binary Search & Double Polynomial Rolling Hash

## 1. Predicate Monotonicity

The predicate $P(L)$ (*"there is a common contiguous subarray of $A$ and $B$ of length $L$"*) is monotonic: every prefix of a length-$L$ match is also a match. On $[0, \min(N, M)]$, $P(L)$ is `True, ..., True, False, ..., False`, so **binary search** finds $L^*$ in $\lceil \log_2(\min(N, M) + 1) \rceil \le 17$ steps.

## 2. $O(1)$ Window Hash via Prefix Hashes

For prime modulus $M_k$ and base $B_k$, precompute powers $B_k^t \bmod M_k$ and prefix hashes once in $O(N + M)$:

$$P_k[0] = 0, \qquad P_k[i + 1] = (P_k[i] \cdot B_k + x_i) \bmod M_k.$$

Any window $x[i \dots i + L - 1]$ is hashed in $O(1)$:

$$H_k(i, L) = (P_k[i + L] - P_k[i] \cdot B_k^L) \bmod M_k.$$

Evaluating $P(L)$ takes $O(N + M)$: insert length-$L$ window hashes of the shorter array into `HashSet<Long>` and probe the other array.

## 3. Collisions & 64-Bit `long`

At $N = M = 10^5$, there are up to $N \cdot M = 10^{10}$ window pairs. A single $31$-bit modulus ($M_1 = 10^9 + 7$) suffers $\frac{NM}{M_1} \approx 10$ expected birthday-paradox collisions per step (`WA`). **Double hashing** ($M_1 = 10^9 + 7$, $M_2 = 10^9 + 9$, key `(h1 << 32) | h2`) expands the space to $\approx 10^{18}$ ($\sim 10^{-8}$ collision rate). Randomized bases $B_1, B_2 \in [10^8, M_k - 2]$ prevent anti-hash inputs. In Java, use `long` and normalize negative remainders (`if (x < 0) x += MOD`).

## 4. Tie-Breaking & Complexity

For $L^* > 0$, build `HashMap<Long, Integer> firstInA` with `putIfAbsent(key, i)` (earliest `posA` only), then scan all windows of $B$ keeping the lexicographical min `(posA, j)`. For the true optimum $(a^*, b^*)$, `firstInA.get(h*) == a*` holds, guaranteeing exact reconstruction.

- **Time:** $O((N + M) \log \min(N, M))$. **Memory:** $O(N + M)$.