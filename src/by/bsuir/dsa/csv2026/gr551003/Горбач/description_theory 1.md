## Sweep Line (Scanline) Method

The core bottleneck of this problem is that the observation timeline $T \le 10^9$ is vastly larger than the number of tasks $N \le 2 \cdot 10^5$. Simulating every millisecond is far too slow, and unnecessary: during the vast majority of milliseconds, nothing changes in the system.

*Rule of thumb:* whenever a system's state changes only at a finite set of known timestamps, replace the continuous timeline with a sorted list of events and jump directly between them.

### Key Model and Event Ordering

Each task $i$ generates two events:

* $(l_i, +1, i)$ — task $i$ arrives in the system (insertion);
* $(r_i, -1, i)$ — task $i$ finishes (removal).

This produces $2N$ events in total, which we sort in ascending order of timestamp $t$.

**Boundary tie-breaking:** what if one task finishes at timestamp $t$ while another starts at the exact same timestamp $t$? Since each task is active during the **half-open interval** $[l_i, r_i)$, it is already inactive at $t = r_i$. Therefore, when two events share the same timestamp $t$, removal events (`-1`) must be processed **strictly before** insertion events (`+1`).

### Invariant and Sweep Procedure

Let $t_1 \le t_2 \le \dots \le t_{2N}$ be the sorted timestamps of all events. Consider any non-empty elementary half-open interval $[t_k, t_{k+1})$ where $t_k < t_{k+1}$.

* **Invariant:** no task arrives or finishes strictly inside $[t_k, t_{k+1})$, so the set of active tasks $S_k$ remains completely unchanged throughout this entire sub-interval.
* **Correctness:** because all priorities $p_i$ are pairwise distinct, any non-empty set $S_k$ contains a unique task $i^*$ with the maximum priority. This task runs uninterrupted for $(t_{k+1} - t_k)$ milliseconds and contributes $(t_{k+1} - t_k) \cdot c_{i^*}$ credits. If $S_k = \varnothing$, the core is idle and contributes $0$. Summing these contributions across all elementary intervals yields the exact total cost.

When iterating through the sorted events, maintain the timestamp of the previous event `prev`:
1. If `e.t > prev` and the active set is non-empty, add `(e.t - prev) * c_max` to the answer — accounting for the entire traversed interval `[prev, e.t)`.
2. Apply the current event `e` (insert the task into the active set or mark it as finished).
3. Update `prev = e.t`.

### Implementation Pitfalls

1. **Maintaining the maximum in $O(\log N)$:** standard binary heaps (`PriorityQueue`/`std::priority_queue`) do not support removing arbitrary elements from the middle in $O(\log N)$. There are two clean approaches:
   * **Lazy deletion:** push tasks into the max-heap upon arrival and mark them in a boolean array `isActive[id] = false` upon completion. Before computing the cost for `[prev, e.t)`, pop any inactive tasks from the top (`while (!pq.isEmpty() && !isActive[pq.peek().id]) pq.poll()`).
   * **Balanced search tree (`TreeSet`/`std::set`):** directly supports insertion, arbitrary removal, and maximum lookup in $O(\log N)$ time.
2. **$32$-bit integer overflow:** the product of an interval's duration (up to $10^9$) and its cost rate (up to $10^6$) can reach $10^{15}$, overflowing a $32$-bit `int`. Always cast at least one operand to a $64$-bit integer (`long`/`long long`) before multiplying.

### Approach Comparison and Complexity Analysis

| **Approach** | **Time** | **Space** | **Verdict for $N = 2 \cdot 10^5, T = 10^9$** |
|---|---|---|---|
| Millisecond-by-millisecond simulation | $O(T)$ | $O(N)$ | `TL` (Time Limit Exceeded) |
| Pairwise interval comparison | $O(N^2)$ | $O(N)$ | `TL` (Time Limit Exceeded) |
| **Sweep line + max-heap (lazy deletion)** | $O(N \log N)$ | $O(N)$ | `OK` (faster constant factor) |
| **Sweep line + balanced search tree** | $O(N \log N)$ | $O(N)$ | `OK` (simpler implementation) |

* **Time Complexity:** $O(N \log N)$. Sorting $2N$ events takes $O(N \log N)$. With lazy deletion, each of the $N$ tasks is pushed into the heap once and popped at most once, taking $O(N \log N)$ total heap time.
* **Space Complexity:** $O(N)$ to store the tasks, the $2N$ events, and the active task container.