### Core Idea and Monotonicity

Let $P(B)$ be the predicate: "bandwidth $B$ satisfies the SLA for all $N$ segments."

From the recurrence
$$C_i(B) = \max(C_{i-1}(B), t_i) + \frac{s_i}{B}$$
it follows by induction that increasing $B$ never increases any completion time $C_i(B)$. Therefore, $P(B)$ is **monotonic**: if $P(B) = \text{true}$, then $P(B') = \text{true}$ for all $B' > B$.

This enables **binary search on the answer** over $[1, B_{\max}]$:
1. First check $P(B_{\max})$. If it is false, no valid bandwidth exists and we output `-1`.
2. Otherwise, binary search for the smallest $B \in [1, B_{\max}]$ such that $P(B) = \text{true}$.

### Exact Integer Verification (Avoiding Floating-Point Errors)

Simulating $C_i$ using floating-point arithmetic (`double`) risks accumulated rounding errors across $2 \cdot 10^5$ steps, which can misclassify tight boundary cases where $C_i = t_i + D$.

Multiply both the recurrence and the SLA inequality by the positive integer $B$, and let $X_i = B \cdot C_i$:
$$X_0 = 0, \qquad X_i = \max(X_{i-1}, B \cdot t_i) + s_i$$
The SLA condition $C_i \le t_i + D$ becomes an exact integer comparison:
$$X_i \le B \cdot (t_i + D)$$

### 64-Bit Overflow Safety

Given $B \le 10^9$, $t_i \le 10^9$, and $D \le 10^9$:
- the upper bound is $B \cdot (t_i + D) \le 10^9 \cdot 2 \cdot 10^9 = 2 \cdot 10^{18}$;
- because we return `false` immediately upon violation, at every step $X_{i-1} \le 2 \cdot 10^{18}$, so $X_i \le 2 \cdot 10^{18} + 10^9$.

All intermediate values fit safely in a signed 64-bit integer (`long` / `int64_t`, max $\approx 9.22 \cdot 10^{18}$), while a 32-bit `int` would overflow.

### Complexity Analysis

- **Time:** $O(N \log B_{\max})$. Each feasibility check runs in $O(N)$, and binary search takes at most $\lceil \log_2 B_{\max} \rceil \le 30$ iterations.
- **Space:** $O(N)$ to store arrays $t$ and $s$ ($O(1)$ auxiliary space per check).
