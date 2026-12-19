## Approach: Prefix Dynamic Programming

The problem asks to partition the sequence of laps $[1, L]$ into consecutive stints on fresh tyre sets while minimizing total race time. Because cumulative time loss from degradation grows quadratically with stint length and compound choices interact with FIA regulations and pit losses, a greedy strategy fails and dynamic programming is required.

### 1. Stint Cost and Prefix Sums

Index the compounds by $c \in \{0, 1, 2, 3\}$ (`Soft`, `Medium`, `Hard`, `Intermediate`). Precompute a prefix sum array $\text{pref}[i]$ storing the number of dry laps (`D`) among the first $i$ laps ($\text{pref}[0] = 0$).

For a stint of length $s = i - p$ covering laps $(p, i]$:
* dry laps in the stint: $\text{dry}(p, i) = \text{pref}[i] - \text{pref}[p]$;
* wet laps in the stint: $\text{wet}(p, i) = s - \text{dry}(p, i)$.

If $c \in \{0, 1, 2\}$ and $\text{wet}(p, i) > 0$, the stint is invalid. Using the arithmetic progression sum formula, the cost of a valid stint is computed in $O(1)$:

$$\text{cost}(c, p, i) = s \cdot b_c + \frac{s(s - 1)}{2} \cdot d_c + [c = 3] \cdot \text{dry}(p, i) \cdot H$$

where the Iverson bracket $[c = 3]$ equals $1$ when $c = 3$ and $0$ otherwise, applying the overheating penalty exclusively to `Intermediate` tyres.

### 2. DP State and Flag Invariant

Let $\text{dp}[i][c][f]$ be the minimum time to finish the first $i$ laps such that the final stint uses compound $c$, and $f \in \{0, 1\}$ indicates whether the FIA regulation is satisfied:
* $f = 1$ — satisfied (at least two distinct dry compounds have been used in a dry race; in a wet race where $\text{pref}[L] < L$, the rule is waived so every valid stint immediately gets $f = 1$);
* $f = 0$ — in a dry race, every stint so far has used the same compound (which must therefore equal the last compound $c$).

All DP entries are initialized to $+\infty$.

### 3. Base Cases and Transitions

For each lap $i \in [1, L]$, allowed compound $c$ ($c \ne 3$ in a dry race), and stint length $s \in [1, \min(i, m_c)]$, let $p = i - s$:

* **Opening stint ($p = 0$, no pit stop):**
  $$f_0 = \begin{cases} 1, & \text{if } \text{pref}[L] < L \\ 0, & \text{if } \text{pref}[L] = L \end{cases}$$
  $$\text{dp}[i][c][f_0] = \min\big(\text{dp}[i][c][f_0],\ \text{cost}(c, 0, i)\big)$$

* **Subsequent stints ($p > 0$, pit loss $P$):** for all reachable previous states $(c_{\text{prev}}, f_{\text{prev}})$ with $\text{dp}[p][c_{\text{prev}}][f_{\text{prev}}] < +\infty$, set $f_{\text{new}} = [f_{\text{prev}} = 1 \lor c \ne c_{\text{prev}}]$:
  $$\text{dp}[i][c][f_{\text{new}}] = \min\big(\text{dp}[i][c][f_{\text{new}}],\ \text{dp}[p][c_{\text{prev}}][f_{\text{prev}}] + P + \text{cost}(c, p, i)\big)$$

### 4. Answer and Complexity

The final answer is $\min_{c \in \{0, 1, 2, 3\}} \text{dp}[L][c][1]$, or `-1` if this value remains $+\infty$.

Let $K = 4$ be the number of compounds.
* **Time complexity:** $O(L^2 \cdot K^2)$. Since $s \le i$, there are $\frac{L(L + 1)}{2}$ pairs $(i, s)$, yielding at most $\frac{200 \cdot 201}{2} \cdot 2K^2 \approx 6.4 \cdot 10^5$ inner-loop iterations for $L \le 200$.
* **Space complexity:** $O(L \cdot K)$ for the DP table and prefix sums. 64-bit signed integers (`long`) are required to avoid overflow since total race times can exceed $2^{31} - 1$.