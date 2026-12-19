# Tail-Latency Request Hedging

## Engineering Context and Problem Statement

In high-throughput distributed storage systems and microservice APIs, tail latency ($p_{99}$) is frequently dominated by transient slowdowns on individual replicas caused by garbage-collection pauses, noisy neighbors, or background disk compaction. To curb tail spikes, an API gateway can issue **hedged requests**: for selected incoming calls, the gateway sends a speculative duplicate RPC to a standby replica and returns whichever response arrives first.

However, hedging every request indiscriminately doubles backend load and can trigger cascading **retry storms** under stress. To keep extra traffic strictly bounded, the gateway enforces a **token bucket** rate limiter with burst capacity $B$ tokens and a constant refill rate of $R$ tokens per second. Each hedged request consumes exactly $1$ token; if the bucket is empty, the request proceeds normally without a backup RPC.

Using shadow traffic replay from a production observation window, the infrastructure team collected a trace of $N$ requests, recording for each request $i$:

- its arrival timestamp $t_i$ in integer seconds, with $t_1 \le t_2 \le \dots \le t_N$;
- the latency reduction $g_i \ge 0$ (in milliseconds) achieved if request $i$ is hedged.

To benchmark how close their live online heuristic is to ideal decisions, engineers want to compute the **theoretical offline maximum** total latency saved over the entire trace while strictly obeying the token-bucket constraints. When $N \le 2 \cdot 10^5$ and $B \le 10^9$, brute force is exponential, dynamic programming over token counts requires $O(N \cdot B)$ time and space, and naive greedy heuristics (such as taking every immediately available hedge or swapping out the smallest previously accepted gain with a min-heap) fail due to capacity clamping when the bucket overflows.

## Formal Model and Assumptions

Let $a_i$ denote the number of tokens in the bucket immediately before processing request $i$, and let $u_i$ denote the number of tokens remaining immediately after processing request $i$.

1. At the start of the trace (immediately before request $1$ arrives at $t_1$), the bucket starts **full**: $a_1 = B$.
2. Between request $i - 1$ and request $i$ ($2 \le i \le N$), $R \cdot (t_i - t_{i-1})$ new tokens arrive, capped by the bucket capacity $B$:
   $$a_i = \min\big(B,\; u_{i-1} + R \cdot (t_i - t_{i-1})\big).$$
3. For each request $i \in \{1, \dots, N\}$, you choose $y_i \in \{0, 1\}$:
   - if $y_i = 0$ (no hedge), then $u_i = a_i$;
   - if $y_i = 1$ (hedged), the condition $a_i \ge 1$ must hold, and $u_i = a_i - 1$ tokens remain.

Choose $(y_1, \dots, y_N) \in \{0, 1\}^N$ satisfying the rules above to maximize total latency saved:
$$\sum_{i=1}^{N} y_i \cdot g_i.$$

**Model assumptions:**
- Spending $1$ token occurs instantaneously upon request arrival at $t_i$, and issuing a backup RPC does not alter the timestamps of other requests.
- Multiple requests may share the same timestamp ($t_i = t_{i+1}$), in which case zero refill occurs between them and they are processed in input order.
- Each latency reduction $g_i$ is independent of hedging decisions on other requests (backend load protection is fully modeled by the token-bucket parameters $B$ and $R$).

## Input Format

The first line contains three integers $N$, $B$, and $R$ — the number of requests, the token-bucket capacity, and the refill rate in tokens per second.

Each of the next $N$ lines contains two integers $t_i$ and $g_i$ — the arrival timestamp and the hedging latency reduction of the $i$-th request.

## Output Format

Print a single integer — the maximum possible total latency reduction across all hedged requests.

## Constraints

- $1 \le N \le 2 \cdot 10^5$
- $1 \le B \le 10^9$
- $0 \le R \le 10^9$
- $0 \le t_1 \le t_2 \le \dots \le t_N \le 10^9$
- $0 \le g_i \le 10^9$

*Note:* intermediate token counts $u_{i-1} + R \cdot (t_i - t_{i-1})$ (up to $10^{18} + 10^9$) and the final answer (up to $2 \cdot 10^{14}$) can exceed 32-bit signed integers. Use a 64-bit signed integer type (`int64_t` / `long long`).

## Examples

### Example 1

**Input:**
```text
5 2 1
0 1
0 2
1 10
1 10
1 10
```

**Output:**
```text
22
```

**Explanation of Example 1:**  
The bucket starts with $B = 2$ tokens.
- Spending both tokens greedily at $t = 0$ leaves $0$ tokens; only $1$ token refills by $t = 1$, allowing just one $10$ to be hedged for a total of $1 + 2 + 10 = 13$.
- Hoarding both tokens at $t = 0$ causes the $+1$ refill at $t = 1$ to overflow $B = 2$ ($2 + 1 \to 2$), losing $1$ token and allowing only two $10$s to be hedged for $10 + 10 = 20$.
- **Optimal schedule:** at $t = 0$, skip request $1$ and hedge request $2$ ($g_2 = 2$), leaving $u_2 = 1$ token. At $t = 1$, the bucket refills to $a_3 = \min(2, 1 + 1) = 2$ without overflow waste, allowing both requests $3$ and $4$ ($10 + 10$) to be hedged. Total saved: $2 + 10 + 10 = 22$.

### Example 2

**Input:**
```text
4 1 1
0 5
1 8
1 10
2 4
```

**Output:**
```text
19
```

**Explanation of Example 2:**  
With capacity $B = 1$, requests $2$ and $3$ both arrive at $t = 1$, so at most one of them can be hedged; picking request $3$ ($g_3 = 10$) is strictly better. Meanwhile, hedging request $1$ at $t = 0$ ($g_1 = 5$) uses the initial token that would otherwise be overwritten by the refill at $t = 1$. At $t = 2$, another token arrives for request $4$ ($g_4 = 4$). Total saved: $5 + 10 + 4 = 19$.