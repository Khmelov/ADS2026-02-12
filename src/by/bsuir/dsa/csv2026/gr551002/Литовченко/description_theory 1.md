# Short Theory: Tail-Latency Request Hedging

## Why Simple Approaches Fail

1. **Dynamic Programming** over states $(i, u_i)$ (maximum gain over the first $i$ requests leaving $u_i$ tokens) is exact, but takes $O(N \cdot B)$ time and memory, which explodes for $B \le 10^9$.
2. **Online Greedy** (hedging whenever a token is available) wastes burst budget on low-value requests right before high-latency spikes.
3. **Left-to-Right Exchange Heap** (Moore–Hodgson style min-heap swapping) also fails. Once the bucket hits capacity $B$, refunding an earlier hedge merely increases overflow waste without freeing a token past the saturation point. Even if we clear the heap whenever $a_k = B$, removing an earlier item can *create* a new saturation $a_m = B$ downstream and block a second swap (on Example 1, this heuristic erroneously reports $30$ instead of $22$).

## Key Model: Matroid Structure and Exchange Argument

Let $r_i = R \cdot (t_i - t_{i-1})$ for $i \ge 2$. Call a subset $S \subseteq \{1, \dots, N\}$ **feasible** if all requests in $S$ can be hedged under capacity $B$ and refill rate $R$. We prove that processing requests with $g_i > 0$ in non-increasing order of $g_i$ and accepting each $i$ whenever feasibility is preserved yields a **global optimum**.

Let $S$ be the greedy set and let $S^*$ be an optimal set (containing no $g_j = 0$ elements) that matches $S$ on the longest possible prefix of the sorted order. Suppose $S \neq S^*$, and let $i$ be the first index in sorted order where they differ. Since both share the prefix $S_{\text{pref}}$ processed before $i$, and greedy only rejects infeasible candidates, we must have $i \in S \setminus S^*$.

If $S^* \cup \{i\}$ is feasible, we can simply add $i$ without decreasing the sum. Otherwise, adding $i$ to $S^*$ violates token non-negativity at some **earliest** index $k_1 \ge i$. Along $S^*$'s trajectory, we have $u^*_{k_1} = 0$, $u^*_m \ge 1$ for all $i \le m < k_1$, and no strict overflow ($u^*_{m-1} + r_m > B$) occurs on $(i, k_1]$ (otherwise the $-1$ shift would be absorbed before reaching $k_1$).

Let $k_0$ ($1 \le k_0 \le i$) be the **latest** index $\le i$ where $a^*_{k_0} = B$ (such $k_0$ always exists since $a^*_1 = B$). On $(k_0, k_1]$, $S^*$ incurs zero overflow waste, so exact token conservation holds:
$$\sum_{m=k_0}^{k_1} y^*_m = B + \sum_{m=k_0+1}^{k_1} r_m.$$
Meanwhile, any feasible schedule — including $S_{\text{pref}} \cup \{i\}$ — starts step $k_0$ with at most $B$ tokens and ends step $k_1$ with $u_{k_1} \ge 0$, so it can hedge at most $B + \sum_{m=k_0+1}^{k_1} r_m$ requests in $[k_0, k_1]$. Since $i \in [k_0, k_1]$ is in $(S_{\text{pref}} \cup \{i\}) \setminus S^*$, there must exist some $j \in (S^* \setminus S_{\text{pref}}) \cap [k_0, k_1]$, which satisfies $g_j \le g_i$.

Define $S' = (S^* \setminus \{j\}) \cup \{i\}$ (total gain $\ge$ that of $S^*$):
- If $i < j \le k_1$, the trajectory shifts by $-1$ on $[i, j - 1]$, staying $\ge 0$ because $u^*_m \ge 1$ before $k_1$, and cancels back to $u^*_m$ for all $m \ge j$.
- If $k_0 \le j < i$, removing $j$ shifts the trajectory up by $+1$ on $[j, i - 1]$. By choice of $k_0$, $a^*_m < B$ for all $m \in (k_0, i]$; since all quantities are **integers**, $a^*_m \le B - 1$, so the $+1$ shift never hits the cap $B$, reaches $i$ intact, and cancels with $-1$ at $i$, leaving $u'_m = u^*_m$ for all $m \ge i$.

Hence $S'$ is feasible, optimal, and agrees with $S$ on a strictly longer prefix. By induction, the greedy algorithm is exact (formally, feasible subsets form an integer-capacitated gammoid matroid).

## Trajectory Shift Invariant and Lazy Segment Tree

First compute the baseline trajectory with no hedges ($y_k = 0$):
$$u_1 = B, \qquad \text{raw}_k = u_{k-1} + R \cdot (t_k - t_{k-1}), \qquad u_k = \min(B, \text{raw}_k), \qquad w_k = \max(0, \text{raw}_k - B),$$
where $w_k$ is the excess overflow tokens discarded before request $k$.

![Token-bucket trajectory shift invariant](img/token_bucket_trajectory.png)

Suppose we have accepted a feasible subset and want to test request $i$. Spending $1$ token at $i$ shifts $u_k$ down by $1$ for $k = i, i + 1, \dots$ until the **first** index $k^* > i$ with remaining overflow $w_{k^*} > 0$ (or $k^* = N + 1$ if none exists):

- For $k \in [i, k^* - 1]$, $w_k = 0$, so both $\text{raw}_k$ and $u_k$ decrease by $1$.
- At step $k^*$, $\text{raw}_{k^*} = u_{k^*-1} + r_{k^*}$ decreases by $1$, yet $w_{k^*} \ge 1$ ensures $\text{raw}_{k^*} - 1 \ge B$, so $u_{k^*} = \min(B, \text{raw}_{k^*} - 1) = B$ **remains unchanged**, while $w_{k^*}$ decrements by $1$. Every $u_k$ for $k \ge k^*$ is untouched.

Therefore, adding request $i$ is feasible if and only if:
$$\min_{i \le k < k^*} u_k \ge 1.$$
When feasible, we add $g_i$ to the answer, subtract $1$ across $u[i \dots k^* - 1]$, and decrement $w_{k^*}$ by $1$ (if $k^* \le N$).

## Complexity

- Maintain $u[1 \dots N]$ with a **Lazy Segment Tree** (supporting `range_min` and `range_add`) and indices with $w_k > 0$ in an ordered set (`std::set`).
- **Time:** $O(N \log N)$ — sorting plus at most $N$ calls to `upper_bound`, `range_min`, and `range_add`, each taking $O(\log N)$.
- **Space:** $O(N)$ for the arrays, segment tree, and active overflow set.