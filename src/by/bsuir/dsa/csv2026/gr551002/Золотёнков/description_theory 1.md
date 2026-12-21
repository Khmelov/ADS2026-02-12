---

title: Task Scheduling with a Topic Constraint
weight: 2
authors: []
created: 2026

---

In this problem, we need to split tasks into days so that the total duration in each day is at most $480$ minutes and at most two topics appear in each day. Each task is executed exactly once and cannot be split across days. We need to minimize the number of days and return the execution order of tasks for each day.

In general, the problem is NP-hard: it generalizes Bin Packing with an additional constraint on the number of topics per day. Therefore, the number of tasks is limited in the statement: $m \le 16$. This allows us to solve the problem exactly using bitmasks.

Bitmasks

Number the tasks $0, \ldots, m-1$. A subset of tasks executed on one day is represented by a bitmask mask.

For each mask, precompute:

· sum[mask] — the total duration of the tasks in the mask;
· topics[mask] — a bitmask of topics appearing in the tasks of the mask;
· valid[mask] — whether these tasks can be executed on one day.

A day is valid if:

\text{sum}[mask] \le 480
\quad\text{and}\quad
\operatorname{popcount}(\text{topics}[mask]) \le 2.

Topics can be compressed: it is enough to store only the topics that actually appear among the $m$ tasks in the topic mask. Otherwise, with $n \le 10^5$, the topic bitmask would not fit into a machine word.

If at least one task has duration greater than $480$, the answer is -1.

DP over Masks

Let dp[mask] be the minimum number of days needed to execute all tasks in the mask.

Base case:

dp[0] = 0.

Transition:

dp[mask] = 1 + \min_{\substack{sub \subseteq mask \\ valid[sub]}} dp[mask \setminus sub].

That is, we choose a subset sub of tasks that can be executed on one day and solve the remaining problem.

To reconstruct the schedule, store parent[mask] = sub, the subset on which the minimum is achieved. Then go from the full mask to zero and reconstruct the days.

The order of tasks within a day does not affect validity, so we can output the task IDs from sub in increasing order.

Example

Let

```text
n = 2
topic = [0, 0, 1, 1]
duration = [300, 240, 180, 360]
```

For example, the following days are valid:

```text
{0, 2}: 300 + 180 = 480, topics 0 and 1
{1}:    240, topic 0
{3}:    360, topic 1
```

We get the schedule:

```text
[
  [0, 2],
  [1],
  [3]
]
```

The number of days is $3$.

Complexity

Precomputing masks takes $O(m 2^m)$.

Enumerating all submasks for all masks takes

\sum_{mask} 2^{\operatorname{popcount}(mask)} = 3^m.

For $m \le 16$, this is about $43$ million operations, which fits within the limits.

Memory:

O(2^m).

Bonus: Why Not Greedy

Filling a day greedily "while it fits" does not guarantee the minimum number of days even without the topic constraint. For example, durations $300, 240, 180, 360$ with capacity $480$ can be packed into $3$ days, but an unfortunate greedy choice may produce more.

The constraint "at most two topics per day" makes the problem even less friendly to greedy heuristics, so for small $m$ we use exact subset DP.