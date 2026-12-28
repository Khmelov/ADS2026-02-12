# Choosing a Timeout Within a Waiting Budget
 
An API gateway calls an external service. While a call is in progress, it holds a connection from a pool. Slow calls can exhaust the pool, so the gateway is given a timeout $T$: a call that would take $d$ ms holds a connection for exactly $\min(d, T)$ ms.
 
The logs contain the durations of $N$ calls made without a timeout. Answer $Q$ independent queries: for a budget $B$ (total connection holding time, ms), find the largest **integer** timeout $T \ge 0$ such that
 
$$\sum_{i=1}^{N} \min(d_i, T) \le B.$$
 
If the budget is not exceeded even without a timeout, that is $\sum d_i \le B$, print $-1$. Retries and other effects are ignored.
 
## Input
 
The first line contains $N$ and $Q$. The second line contains $N$ integers $d_i$. The third line contains $Q$ integers $B_j$. Values are in arbitrary order and may repeat.
 
## Output
 
Print $Q$ lines: the answer to each query, in input order.
 
## Constraints
 
- $1 \le N, Q \le 2 \cdot 10^5$
- $1 \le d_i \le 10^9$
- $0 \le B_j \le 10^{18}$
 
## Example
 
Input:
 
```
4 4
100 20 300 50
200 70 470 3
```
 
Output:
 
```
65
17
-1
0
```
 
Explanation: for $B=200$ and $T=65$ the sum is $20+50+65+65=200$, while $T=66$ gives $202$. For $B=3$ even $T=1$ gives $4$, so the answer is $0$.
 