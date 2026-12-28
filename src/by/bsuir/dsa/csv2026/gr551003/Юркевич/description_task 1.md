# Maximum Latency in a Rate-Limiter Sliding Window

## Difficulty level
medium

## Context

An API gateway protects the backend from request storms: for each key (IP address, token) it enforces a limit "no more than $K$ requests within the last $T$ seconds". To react in time and not miss bursts, on every incoming request the gateway must know the **maximum latency among requests that fall into the sliding window** $[t - T,\ t]$: this value drives the alert threshold and the throttling decision.

A naive implementation stores all timestamps and scans the whole window on every request. With a stream of up to $2 \cdot 10^5$ events and a wide window this is $O(N \cdot W)$ and times out under load. The stream must be processed in a single pass.

## Problem statement

Given a stream of $N$ events $(t_i, v_i)$, where $t_i$ is the timestamp in seconds (strictly increasing) and $v_i$ is the request latency. A window size $T$ is given. For every $i$ from $1$ to $N$, find the maximum $v_j$ over all $j$ such that

$$
t_i - T \le t_j \le t_i.
$$

The window is **inclusive** on both ends: an event at the boundary $t_j = t_i - T$ belongs to the window. Event $i$ always belongs to its own window, since $t_i - T \le t_i$.

## Input format

First line: $N$ and $T$ ($1 \le N \le 2\cdot10^5$, $0 \le T \le 10^9$).

Next $N$ lines: pairs $t_i,\ v_i$ ($0 \le t_i \le 10^9$, $0 \le v_i \le 10^9$). It is guaranteed that $t_1 < t_2 < \dots < t_N$.

## Output format

$N$ lines: for each $i$, the maximum $v$ in the window $[t_i - T,\ t_i]$.

## Constraints

- $1 \le N \le 2\cdot10^5$;
- $0 \le T \le 10^9$;
- $0 \le t_i \le 10^9$, $t_i$ strictly increasing;
- $0 \le v_i \le 10^9$.

## Example explanation

Stream: $(1,5),\ (2,3),\ (4,8)$, window $T = 2$.

- $i=1$: window $[-1, 1]$ → only $(1,5)$ → max $5$.
- $i=2$: window $[0, 2]$ → $(1,5),(2,3)$ → max $5$.
- $i=3$: window $[2, 4]$ → $(2,3),(4,8)$, event $(1,5)$ is already outside ($1 < 2$) → max $8$.