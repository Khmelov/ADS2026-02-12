# Brief Theory

## Reduction to prefix sums

For each transaction, compute the prefix sum of the balance:
$$B_0 = 0, \qquad B_i = B_{i-1} + d_i \quad \text{for } 1 \le i \le N.$$

Then the balance before transaction $l$ is $B_{l-1}$, and the balance after transaction $i$ is $B_i$. The drawdown on $[l, r]$ is how far the minimum balance inside the range fell below $B_{l-1}$:
$$\text{drawdown}(l, r) = \max\left(0,\; B_{l-1} - \min_{l \le i \le r} B_i\right).$$

The problem reduces to a Range Minimum Query (RMQ) over the array $B$.

## Naive solution and its complexity

For each query, scan all $i$ from $l$ to $r$ and find the minimum. One query takes $O(N)$, and all $Q$ queries take $O(NQ)$. With $N, Q \le 2 \cdot 10^5$, that is $4 \cdot 10^{10}$ operations, which does not fit the time limit.

## Sparse table

This is a data structure for static RMQ. Preprocessing:
$$\text{st}[0][i] = B_i, \qquad \text{st}[k][i] = \min\left(\text{st}[k-1][i],\; \text{st}[k-1][i + 2^{k-1}]\right).$$
Here $\text{st}[k][i]$ is the minimum over the segment of length $2^k$ starting at $i$.

For a query $[l, r]$, let $k = \lfloor \log_2(r - l + 1) \rfloor$; then
$$\min_{l \le i \le r} B_i = \min\left(\text{st}[k][l],\; \text{st}[k][r - 2^k + 1]\right).$$
The two segments of length $2^k$ cover the whole $[l, r]$, so their minimum is the answer.

## Correctness

Prefix sums exactly describe the balance after each transaction. The minimum on a segment is the deepest balance drop inside it. The difference $B_{l-1} - \min$ is the drawdown relative to the starting value. The outer $\max(0, \cdot)$ handles the case when the balance only grew.

## Complexity

Time: $O(N \log N)$ for preprocessing and $O(1)$ per query, total $O(N \log N + Q)$.
Memory: $O(N \log N)$.
Sums may reach $2 \cdot 10^5 \cdot 10^9 = 2 \cdot 10^{14}$, so a 64-bit type is mandatory (`long` in Java, `long long` in C++).