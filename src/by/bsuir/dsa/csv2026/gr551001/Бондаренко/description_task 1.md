# Peak Load Leveling in a Cloud Scheduler

In a distributed data processing system (such as nightly analytical mart recalculations or background media transcoding), a stream of deferred background jobs arrives. Each job has two parameters: a release time $r_i$, when its input data becomes ready (the job enters the queue), and a hard deadline $d_i$, by which the job must be completely finished.

Executing any job takes exactly $1$ unit of machine time (one scheduler tick) and is non-preemptive. During a single tick, one worker (compute node) can execute at most one job. If a job starts at tick $t$, it finishes at tick $t + 1$, so to meet the deadline, the condition $t + 1 \le d_i$ (i.e., $t \le d_i - 1$) must hold.

Cloud compute capacity is billed based on peak provisioning: if you allocate a cluster of $K$ workers for the entire runtime, you pay for $K$ machines at every tick. Under the SLA, **every job must be completed strictly within its valid time window $[r_i, d_i)$**.

Your task is to implement a scheduler module that, given a list of $N$ jobs, determines the **minimum number of workers $K$** required to guarantee the completion of all jobs before their deadlines, or reports that no valid schedule exists.

### Input Format

The first line contains a single integer $N$ ($1 \le N \le 2 \cdot 10^5$) — the number of background jobs.

The next $N$ lines each contain two integers $r_i$ and $d_i$ ($0 \le r_i, d_i \le 10^9$) — the release time and the deadline of the $i$-th job, respectively.

### Output Format

Print a single integer — the minimum number of workers $K$ required to execute all jobs without missing any deadlines. If it is impossible to complete all jobs regardless of the number of workers (for instance, if $r_i \ge d_i$ for some job), print `-1`.

### Examples

**Example 1**
Input:
```text
4
0 2
0 2
1 2
1 3
```
Output:
```text
2
```

**Example 2**
Input:
```text
3
1 4
2 4
3 4
```
Output:
```text
1
```

**Example 3**
Input:
```text
2
5 5
0 10
```
Output:
```text
-1
```

### Explanation

In **Example 1**, with $K = 2$ workers, the jobs can be scheduled as follows:
* At tick $t = 0$, the first two jobs ($[0, 2)$) are ready. Both run on the two workers and finish by $t = 1$.
* At tick $t = 1$, the third ($[1, 2)$) and fourth ($[1, 3)$) jobs arrive. Both run on the freed workers and finish by $t = 2$, meeting their deadlines.
With $K = 1$, it is impossible to finish all jobs: three jobs have deadlines at $t = 2$, while a single worker can only process two jobs during ticks $0$ and $1$.

In **Example 2**, $1$ worker suffices: run the first job at tick $t = 1$, the second at $t = 2$, and the third at $t = 3$. All finish no later than $t = 4$.

In **Example 3**, the first job has $r_1 = 5$ and $d_1 = 5$. Since execution takes $1$ tick, it cannot finish before $t = 5$.