# API Gateway Timeout Optimization

## Engineering Context

You are designing an API Gateway configuration for a high-load microservice. The Gateway proxies requests to a downstream service that historically shows response time variance from single-digit milliseconds to billions of milliseconds (the latter being the result of degradation or network issues).

For each request, you need to set a single global timeout $T \ge 0$ (an integer number of milliseconds). The request handling policy is as follows:

* **Successful request** ($A_i \le T$): the request completes normally. The cost equals the actual connection holding time $A_i$ (pool resources are occupied for the entire processing duration).
* **Timeout** ($A_i > T$): the request is forcibly aborted. The cost consists of two components:
    * $T$ — connection holding time until abort;
    * $P$ — fixed business penalty for a failed request (lost client, retry attempt, monitoring alert).

The total cost of processing all $N$ requests is:

$$
f(T) = \sum_{i=1}^{N} c_i(T), \quad \text{where } c_i(T) =
\begin{cases}
A_i, & \text{if } A_i \le T \\
T + P, & \text{if } A_i > T
\end{cases}
$$

## Problem Statement

Find an integer timeout value $T \ge 0$ that minimizes the total cost $f(T)$. If multiple values of $T$ yield the same minimum cost, output the **smallest** one (this corresponds to a more aggressive abort policy, which is preferable from a resource release perspective).

### Why Naive Solution Fails

Brute-forcing all possible values of $T$ from $0$ to $\max(A_i)$ requires $O(N \cdot \max(A))$ operations. With $A_i \le 10^9$, this is on the order of $2 \cdot 10^{14}$ operations — the solution won't fit within the time limit even for $N = 1$. An algorithm with $O(N \log N)$ complexity is required.

## Input Format

* The first line contains two integers $N$ and $P$ ($1 \le N \le 2 \cdot 10^5$, $0 \le P \le 10^9$) — the number of requests in historical data and the fixed business penalty for timeout.
* The second line contains $N$ integers $A_1, A_2, \dots, A_N$ ($1 \le A_i \le 10^9$) — actual request execution times in milliseconds.

## Output Format

Output a single integer — the optimal timeout value $T$. If multiple values of $T$ yield the same minimum cost, output the **smallest** one.

## Constraints

* $1 \le N \le 2 \cdot 10^5$
* $0 \le P \le 10^9$
* $1 \le A_i \le 10^9$
* **Data types:** use a 64-bit integer type (`long long` in C++, `long` in Java, `int64` in Go/Rust) to store total costs — with $N = 2 \cdot 10^5$ and $P = 10^9$, the maximum cost can reach $2 \cdot 10^{14}$, which exceeds the 32-bit integer range.
* **Time limit:** $1.0\text{ s}$.
* **Memory limit:** $256\text{ MB}$.

## Examples

### Example 1

**Input:**

```text
3 10
5 15 20
```

**Output:** 

```text
1 0
```

### Example 2

**Input:**

```text
3 100
5 15 20
```

**Output:**

```text
1 20
```