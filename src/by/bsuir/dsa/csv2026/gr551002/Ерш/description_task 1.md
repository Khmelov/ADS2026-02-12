# Peak Memory Reservation

## Context and problem statement

A background job scheduler on a server reserves a fixed memory budget for each job. From the completed-job log, an engineer wants to determine the largest amount of memory reserved simultaneously and when that peak was first reached. This is useful for setting scheduler memory limits and estimating resource requirements.

The log is exported in arbitrary order. Timestamps can be very large, and there may be hundreds of thousands of jobs. Simulating every microsecond or checking every job at every load change would therefore be too expensive.

You are given $N$ records. Record $i$ contains a start time $s_i$, an end time $e_i$, and a memory reservation size $m_i$ in bytes. A job holds exactly $m_i$ bytes during the half-open interval $[s_i,e_i)$: at time $s_i$ the memory is already reserved, and at time $e_i$ it has already been released.

For any integer timestamp $t\ge 0$, the total reservation is

$$R(t)=\sum_{i:\,s_i\le t<e_i}m_i.$$

Compute the peak reservation $P$ and the earliest time $T$ at which it is reached:

$$P=\max_{t\ge 0}R(t),\qquad T=\min\{t\ge 0\mid R(t)=P\}.$$

Assume that the log is complete, all records refer to a single server and a common time origin, and reservations are independent and additive, with no shared pages. Changes at the same timestamp are simultaneous; intermediate states between them are not observed. Actual memory usage, baseline system usage, and other jobs are ignored. Each row describes a separate job, even if several rows are identical.

## Input

The first line contains one integer $N$ — the number of jobs.

Each of the next $N$ lines contains three integers $s_i$, $e_i$, $m_i$ — the start and end times in microseconds relative to a common time origin, and the reservation size in bytes.

## Constraints

- $1 \le N \le 2 \cdot 10^5$;
- $0 \le s_i < e_i \le 10^{18}$;
- $1 \le m_i \le 10^{12}$;
- records may repeat and may appear in arbitrary order.

An empty log and zero-duration jobs are not allowed. The total reservation is at most $2 \cdot 10^{17}$ bytes. Timestamps, sizes, and sums require 64-bit integers.

## Output

Print two integers $P$ and $T$ separated by a space: the maximum total reservation in bytes and the earliest time it is reached in microseconds. If the peak is reached multiple times or persists throughout an interval, print its earliest occurrence. No rounding is required. An answer exists for every valid input, and $P>0$.

## Example 1

**Input**

```text
4
5 9 70
1 5 100
3 7 50
5 8 40
```

**Output**

```text
160 5
```

During $[3,5)$, the reservation is $150$ bytes. At time $5$, the second job has already finished, while the first and fourth jobs have started. During $[5,7)$, the reservation is $70+50+40=160$ bytes. This is the maximum value, first reached at time $5$.

## Example 2

**Input**

```text
2
10 20 8
0 10 8
```

**Output**

```text
8 0
```

At time $10$, one job finishes and the other starts. They never hold memory simultaneously. The peak is $8$ and is first reached at time $0$.
