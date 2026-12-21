## Theoretical Reference in English

### Key Model

Each non-degenerate interval $[l_i, r_i)$ with $l_i < r_i$ is decomposed into two independent events on the timeline:

* at timestamp $l_i$, the number of active sessions changes by $+1$ (session start);
* at timestamp $r_i$, the number of active sessions changes by $-1$ (session end).

Degenerate intervals ($l_i = r_i$) cover no points in $[l_i, r_i)$ and are discarded while reading input.

### Sorting Order and Invariant

When both closing and opening events share the same timestamp $t$, **closing events (`-1`) must be processed before opening events (`+1`)**. This follows directly from the half-open interval definition $[l, r)$: a session ending at $t$ has already released its slot for a new session starting at $t$.

**Invariant:** after processing all events with timestamp $\le t$, the variable `current` holds the exact number of active sessions at time $t$. Because events are scanned in non-decreasing timestamp order, updating the answer only on the strict condition `current > best_count` guarantees that the earliest timestamp $t$ reaching the maximum is recorded.

### Complexity Analysis

* **Time:** $O(N \log N)$ to sort at most $2N$ events, plus $O(N)$ for the linear sweep.
* **Space:** $O(N)$ to store the events array.