# Minimum CI/CD Worker Pool Size Under Queue Wait SLA (Medium)

## Engineering Context

Imagine you maintain the CI/CD infrastructure for a fast-growing engineering organization. Right before an evening release, developers push a burst of commits, and a stream of $N$ build-and-test jobs hits the worker cluster.

Each job $i$ arrives in the queue at timestamp $t_i$ (in milliseconds) and takes $d_i$ milliseconds to execute on any free runner. To keep developer feedback fast, the platform enforces a strict **queue wait SLA**: no job may wait in the queue longer than $L$ milliseconds before starting execution.

Your cloud account enforces a hard quota of at most $M$ concurrently running worker instances. Every extra runner directly increases infrastructure cost, so you need to determine the **minimum number of runners $R$** ($1 \le R \le M$) required to meet the SLA for the entire job stream.

### Why Naive Approaches Fail

1. **Counting overlapping intervals $[t_i, t_i + d_i)$ is incorrect.** Whenever $L > 0$, jobs are allowed to wait in the queue, and delaying one job shifts when its runner becomes free—creating a **cascading queue backlog** for subsequent jobs. You cannot determine feasibility without simulating the queue.
2. **Linearly testing $R = 1, 2, \dots, \min(N, M)$ is too slow.** With $N \le 50\,000$, testing each candidate $R$ with a priority queue takes up to $O(N^2 \log N)$ time, causing timeouts under load. Binary searching on the answer reduces total complexity to $O(N \log^2 N)$.

## Formal Problem Statement

The cluster has $R$ identical runners ($1 \le R \le M$). At timestamp $0$, every runner is idle (its availability time is $0$).

Jobs $1, 2, \dots, N$ arrive in chronological order ($t_1 \le t_2 \le \dots \le t_N$) and are dispatched strictly in **FIFO** order:

- When job $i$ arrives at timestamp $t_i$, it is assigned to the runner with the **smallest availability time** $f_{\min}$ (ties break arbitrarily, as those runners share the same or smaller availability time).
- The actual start time of job $i$ is:
  $$s_i = \max(t_i, f_{\min}).$$
- Its queue wait time is:
  $$w_i = s_i - t_i.$$
- If $w_i > L$, then a pool of $R$ runners **violates the SLA**.
- Otherwise, the chosen runner remains busy until $s_i + d_i$ (half-open interval $[s_i, s_i + d_i)$—if a later job arrives at exactly $s_i + d_i$, the runner is immediately available with zero wait).

Find the minimum integer $R \in [1, M]$ such that $w_i \le L$ for all $1 \le i \le N$, or report that the SLA cannot be satisfied within quota $M$.

### Assumptions

- Context-switching and scheduler dispatch overhead are $0$ ms.
- Jobs are non-preemptive and cannot migrate between runners once started.
- All runners have identical compute speed.

## Input Format

The input is given on **a single line** via standard input (`stdin`), with integers separated by single spaces (no newlines inside the input):

$$N\;\;M\;\;L\;\;t_1\;\;d_1\;\;t_2\;\;d_2\;\;\dots\;\;t_N\;\;d_N$$

where:
- $N$ is the number of jobs in the log;
- $M$ is the maximum runner quota;
- $L$ is the maximum allowed queue wait time (ms);
- $t_i, d_i$ are the arrival timestamp and duration of the $i$-th job (ms).

### Constraints

- $1 \le N \le 50\,000$
- $1 \le M \le 10^9$
- $0 \le L \le 10^9$
- $0 \le t_1 \le t_2 \le \dots \le t_N \le 10^9$
- $1 \le d_i \le 10^9$

> **Integer overflow note:** Accumulated runner finish times can reach $N \cdot \max(d_i) \approx 5 \cdot 10^{13}$, exceeding signed 32-bit integers (`int`). Use 64-bit integers (`long` in Java).

## Output Format

Print a single token:
- the minimum integer $R$ ($1 \le R \le M$) that satisfies the SLA;
- `IMPOSSIBLE` if even using all $M$ runners leaves at least one job waiting strictly longer than $L$ milliseconds.