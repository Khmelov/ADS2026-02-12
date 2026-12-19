## Key model

We need the maximum over the window $[t_i - T,\ t_i]$ for every $i$. Since $t_i$ is increasing, the left window boundary is non-decreasing — the window slides to the right. This allows maintaining the maximum candidates in a **monotonic deque**.

## Invariant

The deque stores pairs $(t, v)$ — a subset of events in the current window, ordered by increasing $t$, with values $v$ **strictly decreasing** from head to tail. The window maximum is always at the head.

Before processing event $i$:

1. **Evict stale:** while the head has $t < t_i - T$, pop it (it is outside the window).
2. **Maintain monotonicity:** while the tail has $v \le v_i$, pop it — such an event can never become the maximum while $i$ with a greater or equal $v$ is in the window (and $i$ lives longer, since $t_i$ is larger).
3. Push $(t_i, v_i)$ to the tail. The head is the answer for $i$.

## Correctness

- Evicting the stale head is correct: all events with $t < t_i - T$ are outside window $i$ and will stay outside for all $j > i$ (the left boundary only grows).
- Popping the tail with $v \le v_i$ is correct: for any future window containing the popped event, it also contains $i$ (since $t_i$ is larger and the left boundary is non-decreasing), and $v_i \ge v$, so the popped event cannot be a strict maximum. For $v = v_i$, event $i$ lives longer, so popping is safe too.
- The head is the maximum: values are strictly decreasing, so the head is the largest in the deque, and the deque contains all maximum candidates.

## Complexity

Each event is pushed once and popped at most once → amortized $O(1)$ per event, $O(N)$ total time. Memory $O(W)$, where $W$ is the number of events in the active window (worst case $O(N)$).