# SLA Task Scheduler with Deadlines

A background worker of a backend service (for example, a nightly database maintenance window or a deferred report generator) receives a queue of $N$ tasks. All tasks are ready to start at time $t = 0$, but the worker runs single-threaded without preemption: tasks are executed strictly one by one, and a running task cannot be interrupted.

Each task $i$ has two parameters:
- $p_i$ — processing duration of the task (in microseconds);
- $d_i$ — strict SLA deadline (in microseconds from $t = 0$): the task succeeds on time if it finishes completely at or before $d_i$.

Tasks may be executed in any order with no idle gaps between them, and any subset of tasks may be skipped (dropped) if they cannot fit within their SLAs. If the worker selects $k$ distinct tasks and executes them in the order $i_1, i_2, \dots, i_k$, then the $m$-th task finishes at time
$$C_m = \sum_{j=1}^{m} p_{i_j},$$
and the schedule is valid if $C_m \le d_{i_m}$ for every $m = 1, 2, \dots, k$.

When up to $200\,000$ tasks accumulate in the queue, naive greedy heuristics (such as sorting solely by duration or solely by deadline without revising previous choices) produce suboptimal answers, while brute force or dynamic programming takes at least $O(N^2)$ time, causing timeouts and excessive memory usage.

Find:
1. $\text{maxTasks}$ — the maximum number of tasks the worker can complete without violating any SLA deadline;
2. $\text{minTotalTime}$ — the minimum possible total processing time of the worker among all valid schedules that complete exactly $\text{maxTasks}$ tasks.

*(Assumptions: context-switching overhead between tasks is ignored, all tasks are available at $t = 0$, and all durations and deadlines are integers.)*

## Input

The first line contains a single integer $N$ — the number of tasks in the queue ($1 \le N \le 200\,000$).

Each of the next $N$ lines contains two integers $p_i$ and $d_i$ — the duration and SLA deadline of the $i$-th task.

Constraints:
- $1 \le N \le 200\,000$;
- $1 \le p_i \le 10^9$;
- $1 \le d_i \le 10^{15}$.

Tasks may be given in any order; durations and deadlines of different tasks may be equal, and tasks with $p_i > d_i$ are allowed.

## Output

Print two space-separated integers:
$$\text{maxTasks} \quad \text{minTotalTime}$$
If no task can be completed on time, print `0 0`.

## Example

**Input**

```text
5
5 6
7 11
3 7
2 11
3 7
```

**Output**

```text
3 8
```

### Explanation

Three tasks can be completed on time: both tasks $(p = 3,\; d = 7)$ and task $(p = 2,\; d = 11)$, executed in non-decreasing order of deadlines:
- the first $(3,\; 7)$ finishes at $3 \le 7$;
- the second $(3,\; 7)$ finishes at $3 + 3 = 6 \le 7$;
- the third $(2,\; 11)$ finishes at $6 + 2 = 8 \le 11$.

Completing $4$ tasks is impossible: even the four shortest tasks require $2 + 3 + 3 + 5 = 13 > 11$ microseconds in total, so the last of them must miss its deadline. Among all valid schedules of $3$ tasks, the minimum total duration is $8$.
