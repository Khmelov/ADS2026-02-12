# Conflicts and Occupancy Blocks in a Task Scheduler

In the scheduler module, a single resource (such as a meeting room, a workflow, or a processing line) handles tasks. Each task occupies a **half-open time interval** $[s, e)$: it begins at time $s$ and ends at time $e$, with the moment $e$ itself being considered free. Consequently, tasks $[10, 20)$ and $[20, 30)$ **do not conflict**.

A user submits a batch of $N$ tasks. Before saving them, the system must quickly answer three questions:

1. How many pairs of tasks conflict in time?
2. How many **contiguous occupancy blocks** are formed when all tasks are combined?
3. What is the total duration of time occupied?

Given that $N$ can be as large as $2 \cdot 10^5$, an $O(N^2)$ approach—comparing every pair of tasks—is too slow. An $O(N \log N)$ solution is required.

## Model

There are $N$ tasks. Task $i$ is defined by a pair of integers $(s_i, e_i)$, where $s_i < e_i$.

**Conflict.** Two distinct tasks $i \ne j$ conflict if their half-open intervals share at least one point; that is,
$$\max(s_i, s_j) < \min(e_i, e_j).$$
Touching at the boundaries (i.e., $e_i = s_j$) does not constitute a conflict. Identical tasks with the same $(s, e)$ are permitted and are considered to conflict with each other. Pairs are unordered; the pair $\{i, j\}$ is counted only once.

**Occupancy Block.** Consider the union of all half-open intervals, $\bigcup_i [s_i, e_i)$. The **maximal connected components** of this union are referred to as occupancy blocks. If one task ends at the same moment the next one begins ($e_i = s_j$), the period of activity remains continuous, and both tasks are considered part of the same block.

**Total occupied time** is the sum of the lengths of all blocks—in other words, the length of the union of all the intervals.

## Input Format

The first line contains an integer $N$.

Each of the following $N$ lines contains two integers, $s_i$ and $e_i$. The tasks may be listed in any order.

## Output Format

Output three lines:

1. $P$ — the number of pairs of conflicting tasks;
2. $B$ — the number of blocks of activity;
3. $U$ — the total occupied time.