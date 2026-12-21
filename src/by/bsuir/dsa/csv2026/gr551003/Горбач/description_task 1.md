# Compute Core Billing

In a cloud service, a single compute core executes background tasks submitted by users one at a time. To generate an accurate invoice at the end of the day, the billing service analyzes the start and completion logs of all $N$ tasks received over the 24-hour period. Your task is **to calculate the total execution cost of the compute core** over the entire observation period.

## Core Operation Rules and Assumptions

The core operates using preemptive priority scheduling:

* Each task $i$ is active in the system during the half-open time interval $[l_i, r_i)$ in milliseconds: it arrives at timestamp $l_i$ and finishes completely by timestamp $r_i$ (at the exact timestamp $r_i$, the task is no longer running).
* Each task has a unique integer priority $p_i$ and an execution cost rate $c_i$ (in billing credits per $1$ millisecond of core time).
* Since there is only one core, at any moment $t$ it executes **exactly one** task — the one with the **highest priority** $p_i$ among all tasks active at that moment ($l_i \le t < r_i$). All other active tasks wait in the queue and consume no resources during that time.
* If a task is preempted by a higher-priority task, its completion time $r_i$ **is not shifted** — it simply does not run during the preemption period.
* If no tasks are active at a given moment, the core remains idle and incurs a cost of $0$.

**Model assumptions:**

* Context switching between tasks is instantaneous and has zero cost.
* All priorities $p_i$ are pairwise distinct, so the active task at any point in time is uniquely determined.

**Performance constraints:** the observation timeline spans up to $T = 10^9$ milliseconds, and the number of tasks reaches $N = 2 \cdot 10^5$. Simulating every millisecond step-by-step requires $O(T)$ operations and will exceed the time limit, while pairwise comparison of task intervals in $O(N^2)$ will time out under heavy load.

## Input Format

The first line contains a single integer $N$ — the number of tasks in the log.

Each of the next $N$ lines contains four integers $l_i, r_i, p_i, c_i$ — the arrival time, completion time, priority, and cost per millisecond of the $i$-th task, respectively.

## Output Format

Print a single integer — the total execution cost of the compute core over the entire period.

**Note:** the answer may exceed the maximum value of a $32$-bit signed integer, so use a $64$-bit integer type (`long` in Java) for calculations and output.

## Constraints

* $1 \le N \le 2 \cdot 10^5$
* $0 \le l_i < r_i \le 10^9$
* $1 \le p_i \le 10^9$, all $p_i$ are pairwise distinct
* $1 \le c_i \le 10^6$

## Examples

### Example 1

**Input**
```text
3
1 10 10 2
3 7 20 5
10 12 5 3
```

**Output**
```text
36
```

**Explanation**

Core execution across time intervals:
1. $[0, 1)$: no active tasks, the core is idle — cost is $0$.
2. $[1, 3)$: only the first task is active ($p_1 = 10, c_1 = 2$) — cost is $(3 - 1) \cdot 2 = 4$.
3. $[3, 7)$: both the first and second tasks are active. The second task has higher priority ($20 > 10$), so it runs ($c_2 = 5$) — cost is $(7 - 3) \cdot 5 = 20$.
4. $[7, 10)$: the second task has finished, so the first task resumes ($c_1 = 2$) — cost is $(10 - 7) \cdot 2 = 6$.
5. $[10, 12)$: at $t = 10$, the first task has already finished and the third task begins ($p_3 = 5, c_3 = 3$) — cost is $(12 - 10) \cdot 3 = 6$.

Total cost: $4 + 20 + 6 + 6 = 36$.

### Example 2

**Input**
```text
2
2 8 100 10
4 6 50 99
```

**Output**
```text
60
```

**Explanation**

The first task is active throughout the entire interval $[2, 8)$ and has a higher priority than the second task ($100 > 50$). Therefore, during $[4, 6)$ the second task never gets access to the core, and the first task runs continuously for all $6$ milliseconds: $(8 - 2) \cdot 10 = 60$.