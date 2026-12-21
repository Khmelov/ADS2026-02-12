Minimum Days to Schedule Tasks with At Most Two Topics per Day

Problem Statement

You are given n topics and m tasks. Each task i belongs to topic topic[i] and has duration duration[i] minutes.

Topics and tasks form a bipartite graph: the vertices are topics and tasks; an edge (topic[i], i) means that task i belongs to topic topic[i].

You need to split all tasks into days and specify an execution order for each day such that:

1. Each task is executed exactly once.
2. A task cannot be split across days.
3. The total duration of tasks in one day does not exceed 480 minutes — 8 hours.
4. Tasks from at most two distinct topics may appear in one day.
5. The order of tasks within a day defines their execution order.

You must minimize the number of days. If there are multiple schedules with the minimum number of days, return any of them.

If at least one task has duration greater than 480 minutes, return -1.

If there are no tasks, return [].

Input Format

```text
n: int
topic: List[int]      # topic[i] — topic of task i, 0 <= topic[i] < n
duration: List[int]   # duration[i] — duration of task i in minutes
```

m = len(topic) = len(duration).

Output Format

```text
List[List[int]]
```

The returned array is the schedule. schedule[d] contains the IDs of tasks executed on day d, in execution order. Task IDs are 0-indexed.

Signature

```python
class Solution:
    def minSchedule(self, n: int, topic: List[int], duration: List[int]) -> List[List[int]]:
        ...
```

Example 1

```text
n = 2
topic = [0, 0, 1, 1]
duration = [300, 240, 180, 360]
```

One optimal answer:

```text
[
  [0, 2],
  [1],
  [3]
]
```

Explanation:

· Day 1: tasks 0 and 2 — topics 0 and 1, total 300 + 180 = 480 minutes.
· Day 2: task 1 — topic 0, 240 minutes.
· Day 3: task 3 — topic 1, 360 minutes.

Total: 3 days. Fewer days are impossible because the total duration is 1080 minutes, and at most 480 minutes can be completed per day.

Example 2

```text
n = 3
topic = [0, 1, 2]
duration = [480, 480, 480]
```

Answer:

```text
[
  [0],
  [1],
  [2]
]
```

Each task takes the entire day, so 3 days are required.

Example 3

```text
n = 1
topic = [0]
duration = [481]
```

Answer:

```text
-1
```

Constraints

```text
1 <= n <= 10^5
0 <= m <= 16
len(topic) == len(duration) == m
0 <= topic[i] < n
1 <= duration[i] <= 10^9
```

An exact solution is required.