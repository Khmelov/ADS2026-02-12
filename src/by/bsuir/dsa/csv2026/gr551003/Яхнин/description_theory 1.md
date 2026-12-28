# Bitwise $L_1$-Distance Optimization Under $p \mathbin{\&} q = 0$

## Core Idea

The constraint $p \mathbin{\&} q = 0$ means that in every binary bit position, at most one of $p$ and $q$ may have a $1$. If $x \mathbin{\&} y = 0$, there is no conflict and the optimal answer is immediately $p = x$, $q = y$ with cost $0$.

When $x \mathbin{\&} y > 0$, the algorithm relies on the following theorem:

> **Theorem.** For any integers $x, y \ge 0$, there exists an optimal pair $(p, q)$ with $p \mathbin{\&} q = 0$ minimizing $|x - p| + |y - q|$ in which **at least one number stays unchanged** ($p = x$ or $q = y$).

This theorem reduces the problem to two symmetric calls of a routine `closestDisjoint(fixed, target)` that finds a non-negative integer $v$ closest to `target` subject to $\text{fixed} \mathbin{\&} v = 0$: once fixing $p = x$ to optimize $q$, once fixing $q = y$ to optimize $p$, and choosing the pair with smaller total distance.

## Proof of Correctness

Let $(p, q)$ be any valid pair ($p \mathbin{\&} q = 0$) with $x \mathbin{\&} y > 0$, and let $k = \lfloor \log_2(x \mathbin{\&} y) \rfloor$ be the highest conflicting bit. Up to symmetry, there are three cases:

1. **$p \le x$ and $q \le y$** (minimizing $(x + y) - (p + q)$, i.e., maximizing $p + q$).
   Above bit $k$, $x$ and $y$ have no conflicts; on bits $\le k$, $p \mathbin{\&} q = 0$ implies $p_{\le k} + q_{\le k} = p_{\le k} \mid q_{\le k} \le 2^{k+1} - 1$. Hence $p + q \le x_{>k} + y_{>k} + 2^{k+1} - 1$. Fixing $p' = x$ and taking $q'$ equal to $y$ above $k$, $0$ at $k$, and $1$ at every bit $< k$ where $x_b = 0$ satisfies $p' \mathbin{\&} q' = 0$ and achieves $p' + q' = x_{>k} + y_{>k} + 2^{k+1} - 1 \ge p + q$.
2. **$p > x$ and $q > y$** (minimizing $p + q$).
   Let $j_p$ and $j_q$ be the highest bits where $p \ne x$ and $q \ne y$, respectively. Then $p_{j_p} = 1, x_{j_p} = 0$ and $q_{j_q} = 1, y_{j_q} = 0$. Since $p \mathbin{\&} q = 0$, $j_p \ne j_q$; assume without loss of generality $j_p > j_q$. Then $y_{j_p} = q_{j_p} = 0$, and $x, y$ do not conflict above $j_p$. Replacing with $p' = x_{>j_p} \mid 2^{j_p}$ and $q' = y$ preserves $p' \mathbin{\&} q' = 0$ with $p' \le p$ and $q' = y < q$, strictly reducing the cost.
3. **$p > x$ and $q < y$** (minimizing $(p - x) + (y - q)$).
   Let $j_p$ be the highest bit where $p \ne x$ ($p_{j_p} = 1, x_{j_p} = 0$), and $j_q$ be the highest bit where $q \ne y$ ($q_{j_q} = 0, y_{j_q} = 1$).
   - If $j_p > j_q$, just as in Case 2, the pair $(x_{>j_p} \mid 2^{j_p},\, y)$ is strictly better.
   - If $j_q > j_p$, set $p' = x$ and $q' = y_{>j_q} \mid ((2^{j_q} - 1) \mathbin{\&} \sim x)$. On bits $< j_q$, we have $p_{\text{lo}} > x_{\text{lo}}$ and $q_{\text{lo}} \le (2^{j_q} - 1) - p_{\text{lo}}$, so $q_{\text{lo}} - p_{\text{lo}} \le (2^{j_q} - 1) - 2p_{\text{lo}} < (2^{j_q} - 1) - 2x_{\text{lo}} = q'_{\text{lo}} - x_{\text{lo}}$, meaning $(p', q')$ has strictly smaller cost.
   - If $j_p = j_q = j$, set $p' = x$ and $q' = y_{>j} \mid 2^j$. The cost of $(p', q')$ is $y_{\text{lo}}$, whereas $(p, q)$ has cost $y_{\text{lo}} + (2^{j+1} + p_{\text{lo}} - x_{\text{lo}} - q_{\text{lo}}) \ge y_{\text{lo}} + 2 > y_{\text{lo}}$.

## Candidate Construction

For a fixed `fixed` and conflict $\text{fixed} \mathbin{\&} \text{target} > 0$, let $k$ be the most significant set bit of $\text{fixed} \mathbin{\&} \text{target}$. The optimal $v$ must be one of exactly two boundary candidates:

1. **Largest $v < \text{target}$**: keep all bits of `target` above $k$, clear bit $k$, and set every bit below $k$ wherever `fixed` has a $0$:

$$
v_{\downarrow} = \bigl(\text{target} \mathbin{\&} \sim(2^{k+1} - 1)\bigr) \mid \bigl((2^k - 1) \mathbin{\&} \sim\text{fixed}\bigr)
$$

2. **Smallest $v > \text{target}$**: find the smallest index $j > k$ where bit $j$ is $0$ in both `fixed` and `target` (i.e., in the mask $\text{fixed} \mid \text{target}$), keep all bits of `target` above $j$, set bit $j$ to $1$, and clear all lower bits:

$$
v_{\uparrow} = \bigl(\text{target} \mathbin{\&} \sim(2^j - 1)\bigr) \mid 2^j
$$

For example, for $x = 123\,(001111011_2)$ and $y = 321\,(101000001_2)$, the highest conflict bit is $k = 6$. Fixing $q = 321$, carrying upward finds the free bit $j = 7$ and yields $v_{\uparrow} = 128\,(010000000_2)$ with cost $|123 - 128| = 5$.

## Complexity and Implementation Notes

- **Time:** $O(\log \max(x, y))$ per test case (at most $30$ iterations to locate bit $j$), or $O(t \log \max(x, y))$ overall for $t$ test cases.
- **Space:** $O(1)$ auxiliary memory.
- **Bit-Width and I/O:** since $x, y < 2^{30}$, bit $30$ of $x \mid y$ is always $0$, guaranteeing $j \le 30$ and $\max(p, q) \le 2^{30} < 2^{31}$. Using 64-bit `long` prevents overflow in shifts such as `1L << (k + 1)` and `1L << j`, while buffered I/O (`BufferedInputStream` and `StringBuilder`) ensures fast execution for up to $t = 10^4$ test cases.
