# Longest Build Queue Wait

Each commit queues a build in a continuous integration (CI) system. The log records when each build entered the queue and how long it took to run.

The team wants to know what would happen with only $K$ runners. Replay the log to find which build would wait the longest, which runner would handle it and how long it would spend in the queue.

Process the log in one pass. Checking every runner for each build would take up to $4 \cdot 10^{10}$ checks.

## Scheduling rules

Runners are numbered from $1$ to $K$. Each runner executes one build at a time without interruption. A given build takes the same time on every runner. All times are integer milliseconds from the start of the observation period. Dispatch takes no time.

Process builds in log order, including those submitted at the same time. Build IDs are their positions in the log, starting at $1$.

For each runner $j$, let $f_j$ be the finish time of its most recently assigned build. Initially, all $f_j = 0$. For each build $(a_i,d_i)$, the scheduler follows these steps.

1. Choose the runner with the smallest $f_j$, breaking ties by smaller runner ID $j$. Among idle runners, this gives priority to the one that has been idle longest.
2. Set the start time to $s_i = \max(a_i,f_j)$. A build may start in the same millisecond that the previous build finishes.
3. Set $f_j = s_i + d_i$. Assignments are final.

The queue wait is $w_i = s_i - a_i$. It excludes execution time.

## Input

The first line contains two integers $N$ and $K$, the number of builds and the number of runners. Each of the next $N$ lines contains two integers $a_i$ and $d_i$, the submission time and execution duration of a build.

## Constraints

- $0 \le N \le 200\,000$, $1 \le K \le 200\,000$.
- $0 \le a_i \le 10^{12}$, $1 \le d_i \le 10^9$.
- $a_i \le a_{i+1}$ for every $1 \le i < N$. Identical lines represent distinct builds.
- Signed $64$-bit integers suffice for all time values.
- Time limit $3$ s, memory limit $256$ MiB.

## Output

Print three space-separated integers $i$, $j$, $w_i$ giving the ID of the build with the longest positive wait, its runner ID and its wait in milliseconds. Break ties by smaller build ID $i$. If the log is empty or every build started immediately, print `-1 -1 0`.

## Example

Input

```text
5 2
0 8
0 3
1 5
2 4
2 1
```

Output

```text
4 1 6
```

The first two builds occupy their runners until times $8$ and $3$, respectively. Build $3$ starts on runner $2$ at time $3$ and finishes at time $8$. Both runners now have the same finish time, so build $4$ gets runner $1$ and build $5$ gets runner $2$. Both wait $8-2=6$ ms. Report build $4$ because it appears first in the log.