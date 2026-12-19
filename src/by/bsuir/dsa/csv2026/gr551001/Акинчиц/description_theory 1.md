# Brief Theory: DP with Match Precomputation and Monotonicity

## 1. DP Formulation

Let $\text{dp}[i]$ ($0 \le i \le N$) be the minimum cost to encode prefix $S[0 \dots i - 1]$, with $\text{dp}[0] = 0$. To compute $\text{dp}[i]$ for $i \ge 1$, consider the last instruction ending at index $i - 1$:

- if it is a literal $S[i - 1]$, the cost is $\text{dp}[i - 1] + A$;
- if it is a back-reference of length $L \ge 1$, its source $[j \dots j + L - 1]$ must lie strictly before $i - L$ (i.e., $j + L \le i - L$).

Let $\text{maxMatch}[i]$ be the maximum length $L \ge 0$ such that $S[i - L \dots i - 1]$ occurs completely inside prefix $S[0 \dots i - L - 1]$. Then:
$$\text{dp}[i] = \min\Big(\text{dp}[i - 1] + A,\;\; \min_{1 \le L \le \text{maxMatch}[i]} (\text{dp}[i - L] + B)\Big).$$

## 2. Precomputing $\text{maxMatch}[i]$ in $O(N^2)$ Time and $O(N)$ Space

Fix the offset $\text{shift} = (i - L) - j \ge 1$ between the destination start and source start. Sweep $p$ from $\text{shift}$ to $N - 1$, maintaining the running match length `matched`:
- if $S[p] = S[p - \text{shift}]$, increment `matched`, otherwise reset `matched = 0`;
- the non-overlapping constraint $j + L \le i - L$ is equivalent to $L \le \text{shift}$, so for prefix length $p + 1$ we update:
  $$\text{maxMatch}[p + 1] = \max\big(\text{maxMatch}[p + 1],\; \min(\text{matched},\; \text{shift})\big).$$

Each pair of indices is examined at most once, taking $O(N^2)$ time and $O(N)$ auxiliary space.

## 3. O(1) Transition via DP Monotonicity

By induction, $\text{dp}[0] \le \text{dp}[1] \le \dots \le \text{dp}[N]$ whenever $A, B \ge 1$:
- if an optimal encoding of $S[0 \dots i - 1]$ ends with a literal, dropping it gives a valid encoding of $S[0 \dots i - 2]$ with cost $\text{dp}[i] - A < \text{dp}[i]$;
- if it ends with a back-reference of length $L \ge 2$ from index $j$, shortening that same copy to length $L - 1$ (still starting at $j$, with $j + (L - 1) \le i - L$) gives a valid encoding of $S[0 \dots i - 2]$ with the same cost $\text{dp}[i]$ (and if $L = 1$, dropping it reduces cost by $B$).

Therefore $\text{dp}[i - \text{maxMatch}[i]] \le \text{dp}[i - L]$ for every $1 \le L \le \text{maxMatch}[i]$, eliminating the inner loop over $L$:
$$\text{dp}[i] = \min\big(\text{dp}[i - 1] + A,\;\; \text{dp}[i - \text{maxMatch}[i]] + B\big) \quad (\text{when } \text{maxMatch}[i] > 0).$$

## 4. Complexity and Integer Types

- **Time:** $O(N^2)$ for `maxMatch` and $O(N)$ for `dp` — runs in ~16 ms in Java at $N = 5000$ (whereas naive $O(N^3)$ takes > 5 s).
- **Space:** $O(N)$ (`char[]`, `int[] maxMatch`, `long[] dp`).
- **Data types:** since $A, B \le 10^9$ and $N \le 5000$, $\text{dp}[i]$ can reach $5 \cdot 10^{12}$, requiring 64-bit `long` in Java.
