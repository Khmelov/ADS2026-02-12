# Layer-by-Layer DP via Prefix and Suffix Minima

## Why Greedy Fails

Always setting $k_t = r_t$ fails on $T = 3, s_0 = 0$, $(c_{\text{hold}}, c_{\text{boot}}, c_{\text{stop}}) = (10, 100, 50)$, $r = [5, 1, 5]$: reactive scaling pays $1210$, while holding $5$ servers costs $650$. Example 2 ($r = [10, 1, 1, 4, 8]$) further shows that an intermediate plateau $k_2 = 8 \notin \{r_2, k_1\} = \{1, 10\}$ beats both $r_2$ and holding $10$.

## Bounding the State Space: $k_t \le M$

Let $M = \max(s_0, \max_{1 \le t \le T} r_t)$, so $k_0 = s_0 \le M$. Clamping any schedule via $\tilde{k}_t = \min(k_t, M)$ preserves $\tilde{k}_0 = k_0$ and $\tilde{k}_t \ge r_t$. Because $x \mapsto \min(x, M)$ is monotone and $1$-Lipschitz, both $\max(0, k_t - k_{t-1})$ and $\max(0, k_{t-1} - k_t)$ shrink or stay equal independently (even when $c_{\text{boot}} \ne c_{\text{stop}}$), so total cost never increases.

## DP Recurrence and Algebraic Speedup to $O(T \cdot M)$

Let $\mathrm{dp}[t][k]$ be the minimum cost over intervals $1 \dots t$ ending with $k_t = k$ (setting $\mathrm{dp}[t][k] = +\infty$ for $k < r_t$), with $\mathrm{dp}[0][s_0] = 0$ and $+\infty$ elsewhere.

Splitting previous state $p$ into $p \le k$ and $p \ge k$ decouples $k$ from $p$:

* **Scale-up ($p \le k$):**

$$
\min_{0 \le p \le k} \big(\mathrm{dp}[t-1][p] + (k - p)c_{\text{boot}}\big) = k \cdot c_{\text{boot}} + \min_{0 \le p \le k} \big(\mathrm{dp}[t-1][p] - p \cdot c_{\text{boot}}\big)
$$

* **Scale-down ($p \ge k$):**

$$
\min_{k \le p \le M} \big(\mathrm{dp}[t-1][p] + (p - k)c_{\text{stop}}\big) = -k \cdot c_{\text{stop}} + \min_{k \le p \le M} \big(\mathrm{dp}[t-1][p] + p \cdot c_{\text{stop}}\big)
$$

The first term is a running prefix minimum over $k = 0 \dots M$; the second is a running suffix minimum over $k = M \dots 0$. Taking the minimum for each $k \ge r_t$ and adding $k \cdot c_{\text{hold}}$ computes the entire layer in linear time.

## Complexity and Extensions

* **Time:** $O(T \cdot M)$ instead of $O(T \cdot M^2)$ ($\sim 8 \cdot 10^6$ ops for $T, M \le 2000$).
* **Space:** $O(M)$ using two 1D `long[M + 1]` arrays.
* **Further optimization:** by piecewise-linear convexity, an optimal schedule always uses values from $\{s_0, r_1, \dots, r_T\}$ (enabling $O(T^2)$ coordinate compression, or $O(T \log T)$ via Slope Trick even for $r_t \le 10^9$).