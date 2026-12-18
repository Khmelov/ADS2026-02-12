# Service Tree Upgrade Planning

## Background

A cloud cluster runs $N$ services in a dependency tree: service `1` is the core platform, and each service $i \ge 2$ depends on parent $p_i$ and can only be upgraded after $p_i$.

For zero-downtime releases with safe single-service rollback, services are upgraded **one by one** (blue-green rollout):
1. the new version of service $i$ starts alongside the old one, temporarily taking $a_i$ MB of free RAM;
2. after health checks, the old version stops and frees $b_i$ MB of RAM.

If free RAM is below $a_i$, an OOM crash occurs. Find the **minimum initial free RAM reserve** $M$ to upgrade all $N$ services. Brute force takes $O(N!)$, bitmask DP takes $O(N \cdot 2^N)$, and frontier greedy ("pick best unlocked service") fails because a heavy parent can unlock a child freeing lots of RAM. With $N \le 2 \cdot 10^5$, an $O(N \log N)$ algorithm is required.

## Formal statement

Given a rooted tree of $N$ services rooted at `1`. For each $i$ ($1 \le i \le N$):
- $p_i$ — parent ($p_1 = 0$; for $i \ge 2$: $1 \le p_i \le N$, possibly $p_i > i$);
- $a_i \ge 0$ — RAM needed to start the new version;
- $b_i \ge 0$ — RAM freed after stopping the old version.

A valid order $\pi = (\pi_1, \dots, \pi_N)$ places $p_i$ strictly before $i$ ($\pi_1 = 1$). Starting with $R = M$, step $t = 1, \dots, N$ checks $R \ge a_{\pi_t}$ and updates $R \leftarrow R - a_{\pi_t} + b_{\pi_t}$. Find the minimum integer $M \ge 0$ admitting a valid order $\pi$.

Assumptions: tree hierarchy (for an arbitrary DAG the problem is NP-hard); strictly sequential rollout; orchestrator overhead is ignored.

## Input and output

First line: $N$. Next $N$ lines: $p_i\ a_i\ b_i$ for $i = 1, \dots, N$.  
Print one integer — minimum reserve $M$ (use 64-bit `long`, answer up to $2 \cdot 10^{14}$).

## Constraints

- $1 \le N \le 2 \cdot 10^5$; $p_1 = 0$, $1 \le p_i \le N$ ($i \ge 2$), tree rooted at `1`
- $0 \le a_i, b_i \le 10^9$

## Examples

### Example 1
**Input:**
```text
5
0 2 2
1 10 0
1 5 0
2 0 20
1 12 0
```
**Output:** `10`  
*Explanation:* frontier greedy picks `3` $(5,0)$ before `2` $(10,0)$, requiring $M = 15$. Optimal `1->2->4->3->5` with $M = 10$: $10 \to 10 \to 0 \to 20 \to 15 \to 3$.

### Example 2
**Input:**
```text
4
0 4 1
1 6 2
2 5 5
3 7 0
```
**Output:** `14`  
*Explanation:* chain `1->2->3->4`: $14 \to 11 \to 7 \to 7 \to 0$.

### Example 3
**Input:**
```text
1
0 100 40
```
**Output:** `100`
