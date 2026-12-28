---
title: Minimum Log Upload Rate
---

## The leaky bucket model

A buffer with a constant upload rate is the classic "leaky bucket" model from networking (traffic shaping). The whole solution is built on one function: the simulation $\text{peak}(R)$, which goes through the events and returns the maximum buffer fill level at rate $R$.

## Simulation $\text{peak}(R)$ in $O(N)$

Go through the events while maintaining the current fill level $L$ and the maximum:

1. Before event $i > 1$, compute $\Delta t = t_i - t_{i-1}$ and set $L \leftarrow \max(0, L - R\Delta t)$.
2. Set $L \leftarrow L + s_i$ and update the maximum.

**Overflow trap.** The value $R \cdot \Delta t$ can reach $2 \cdot 10^{14} \cdot 10^9 = 2 \cdot 10^{23}$, which exceeds the 64-bit maximum ($\approx 9.2 \cdot 10^{18}$). So first check whether the buffer drains completely: $\Delta t \ge \lceil L / R \rceil$. If so, $L = 0$. Otherwise $R \cdot \Delta t < L$, and the subtraction is safe. The fill level itself never exceeds $\sum s_i \le 2 \cdot 10^{14}$ and fits into `long`.

## Question 2: minimum buffer at rate $R_0$

If the capacity is less than the peak, the buffer overflows at the moment of the peak. If the capacity equals the peak, there is no overflow. So the answer is $\text{peak}(R_0)$: a single $O(N)$ simulation with no search at all.

## Question 1: minimum rate for buffer $B$

A direct formula exists: the buffer never overflows if and only if for all $i \le j$

$$\sum_{k=i}^{j} s_k - R \cdot (t_j - t_i) \le B.$$

However, enumerating all pairs takes $O(N^2)$, which is about $2 \cdot 10^{10}$ operations for $N = 2 \cdot 10^5$.

Instead, use **binary search on the answer**. It requires monotonicity: the larger $R$ is, the peak is no larger.

**Proof.** Let $R_1 \le R_2$. By induction over events, at every moment $L^{(2)} \le L^{(1)}$. Initially both are $0$. The function $L \mapsto \max(0, L - R\Delta t)$ is non-decreasing in $L$ and non-increasing in $R$, and adding $s_i$ preserves the inequality. So $\text{peak}(R)$ is non-increasing, and the condition $\text{peak}(R) \le B$ has the form `false … false true … true`. The minimum $R$ with `true` is found by binary search.

**Search bounds and the $-1$ case.**

- $lo = 0$: if the total size of all events is at most $B$, no uploading is needed at all.
- $hi = S = \sum s_i$: at this rate any gap $\Delta t \ge 1$ drains the buffer completely.

So if $\text{peak}(S) > B$, no rate helps: the overflow happens inside a group of events with the same timestamp, where uploading is impossible. In this case the answer is $-1$.

## Why the two questions differ

Both questions are about the same system, but they are solved differently. The buffer capacity is a **result** of the simulation, so it can simply be measured. The rate is a **parameter** of the simulation, so it has to be searched for using monotonicity.

## Complexity

- Time: $O(N \log S)$ for the first question, where $\log_2(2 \cdot 10^{14}) \approx 48$, and $O(N)$ for the second. In total, about $10^7$ simple operations.
- Memory: $O(N)$ to store the events.