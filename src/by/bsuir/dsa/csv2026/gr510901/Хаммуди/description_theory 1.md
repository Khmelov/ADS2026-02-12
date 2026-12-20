## Binary search and prefix sums
 
Sort the durations: $a_1 \le a_2 \le \dots \le a_N$, and compute $P_k = a_1 + \dots + a_k$, $P_0 = 0$.
 
The function $f(T) = \sum \min(a_i, T)$ is non-decreasing. If $B \ge P_N$, the answer is $-1$. Otherwise, binary search for the smallest $k$ such that
 
$$f(a_k) = P_k + (N-k)\,a_k > B.$$
 
**Invariant:** $f(a_{k-1}) \le B < f(a_k)$, so the required $T$ lies in $[a_{k-1}, a_k)$ (with $a_0=0$). On this interval the function is linear: $f(T) = P_{k-1} + (N-k+1)\,T$, hence
 
$$T = \left\lfloor \frac{B - P_{k-1}}{N-k+1} \right\rfloor.$$
 
**Complexity:** $O((N + Q)\log N)$ time and $O(N)$ extra memory (not counting stored answers). Checking every query in $O(N)$ costs $O(NQ) = 4 \cdot 10^{10}$ operations. Sums require a 64-bit type.
 