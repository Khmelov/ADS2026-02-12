# Binary Search on the Answer and Greedy EDF Strategy

A naive approach—iterating over the number of workers $K$ from $1$ to $N$ or simulating every single tick from $0$ to $\max(d_i)$—fails under the constraints $d_i \le 10^9$ and $N \le 2 \cdot 10^5$, leading to a `Time Limit Exceeded` verdict.

# Reduction to Binary Search

First, we check basic feasibility: if any job satisfies $r_i \ge d_i$, no valid schedule exists, and the answer is immediately `-1`.

For valid inputs, the predicate `can_schedule(K)` ("can $K$ workers finish all jobs before their deadlines?") is monotonic: if $K$ workers suffice, then $K + 1$ workers will also suffice. This allows us to apply **binary search on the answer** within $[1, N]$ in $O(\log N)$ iterations.

# Earliest Deadline First (EDF) Greedy Rule

For a fixed $K$, at any active tick $t$ where workers are available and multiple jobs have already arrived ($r_i \le t$), it is always optimal to schedule **jobs with the smallest deadline $d_i$ first**.

**Proof of correctness (Exchange Argument).** Suppose a valid schedule executes job $A$ at tick $t$ while another available job $B$ has an earlier deadline ($d_B < d_A$). If $B$ is executed at a later tick $t' > t$, we can swap $A$ and $B$:
- job $B$ now finishes earlier at tick $t + 1 < t' + 1 \le d_B$, so its deadline remains satisfied;
- job $A$ runs at tick $t'$, and since $t' + 1 \le d_B < d_A$, job $A$ also meets its deadline.

Thus, prioritizing the earliest deadline never compromises schedule feasibility.

# Idle Interval Skipping (Sweep Line and Min-Heap)

To avoid iterating through idle ticks when $d_i \le 10^9$:
1. Sort all jobs in non-decreasing order of release time $r_i$.
2. Maintain the current tick $t$ and a `min-heap` storing the deadlines $d_i$ of all jobs released at or before $t$.
3. If the heap is empty while unscheduled jobs remain, jump directly to the next release time: $t = r_{\text{next}}$.
4. Pop up to $K$ jobs with the earliest deadlines from the heap. If any popped job satisfies $d_i \le t$, it cannot complete by $t + 1$, meaning $K$ is insufficient.
5. Advance the clock by one tick: $t \leftarrow t + 1$.

Since at least one job is removed from the heap on every active tick, the simulation loop runs at most $N$ times.

# Complexity Analysis

- **Time Complexity:** Initial sorting takes $O(N \log N)$. Each `can_schedule(K)` check performs at most $N$ heap insertions and extractions in $O(N \log N)$ time. Binary search takes $O(\log N)$ steps, resulting in $O(N \log^2 N)$ overall time complexity (roughly $3.5 \cdot 10^6$ operations for $N = 2 \cdot 10^5$).
- **Space Complexity:** $O(N)$ to store the job array and the priority queue.