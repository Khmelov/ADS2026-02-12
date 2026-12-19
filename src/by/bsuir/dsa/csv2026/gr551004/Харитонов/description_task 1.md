# State Log Debounce Compression

A system profiler records state transitions of a resource (such as a mutex lock or a worker status) into a compact interval log. Each log entry is represented by a pair $(s_i, d_i)$, where $s_i$ is the state identifier and $d_i$ is the duration of continuous stay in that state (in microseconds). Adjacent entries in the initial log always belong to different states ($s_i \neq s_{i+1}$).

Under heavy load, "flapping" occurs: the resource switches to another state for a short time and immediately reverts. When the number of entries grows up to $N \le 2 \cdot 10^5$, storing and transmitting such noisy transitions causes excessive disk and network overhead. Naively rescanning the log after every collapse takes $O(N^2)$ time and misses latency budgets when processing telemetry batches.

You are allowed to perform a **debounce suppression** operation: choose an internal entry $i$ (having an active left neighbor $L$ and an active right neighbor $R$ in the current log) whose neighbors share the same state:
$$s_L = s_R$$

When this operation is performed, entry $i$ is treated as a spurious spike and absorbed by its surroundings: entries $i$ and $R$ are removed from the log, while entry $L$ merges with $R$, obtaining the updated duration:
$$d_L \leftarrow d_L + d_i + d_R$$

This accumulates a total time distortion equal to the duration of the suppressed entry $d_i$. The total distortion across all performed operations must not exceed the allowed error budget $E$. Note that after merging $L$ and $R$, the updated entry $L$ preserves its state $s_L$, so it may itself become a neighbor of another spike and participate in subsequent operations.

Determine the minimum number of entries that can remain in the log after a sequence of valid debounce suppression operations, as well as the minimum total distortion required to achieve this minimum number of entries.

## Input Format

The first line contains two integers $N$ and $E$ ($1 \le N \le 2 \cdot 10^5$, $0 \le E \le 10^{14}$) — the initial number of log entries and the maximum allowed distortion budget.

Each of the next $N$ lines contains two integers $s_i$ and $d_i$ ($1 \le s_i \le 10^9$, $1 \le d_i \le 10^9$) — the state identifier and the duration of the $i$-th entry. It is guaranteed that $s_i \neq s_{i+1}$ for all $1 \le i < N$.

## Output Format

Print two space-separated integers: the minimum possible number of entries in the compressed log and the minimum total distortion required to achieve this number of entries.

## Example

### Input
```text
7 10
1 100
2 4
1 50
2 3
1 2
2 6
1 80
```

### Output
```text
3 6
```

## Explanation

1. In the initial log of $7$ entries, internal entries with matching neighbor states are $2, 3, 4, 5, 6$. The shortest among them is entry $5$ (`(1, 2)`), whose neighbors both have state $2$. Suppressing it (distortion $= 2 \le 10$) merges entries $4, 5, 6$ into `(2, 3 + 2 + 6) = (2, 11)`. The log becomes: `(1, 100), (2, 4), (1, 50), (2, 11), (1, 80)` ($5$ entries).
2. Among the remaining internal entries, entry $2$ (`(2, 4)`) has the minimum duration and matching neighbor states ($1$). Suppressing it (total distortion $= 2 + 4 = 6 \le 10$) merges entries $1, 2, 3$ into `(1, 154)`. The log becomes: `(1, 154), (2, 11), (1, 80)` ($3$ entries).
3. The only remaining internal entry is `(2, 11)`. Suppressing it requires distortion $11$, which exceeds the remaining budget $10 - 6 = 4$.

Suppressing `(2, 3)` first and then `(2, 4)` would also leave $3$ entries, but with total distortion $3 + 4 = 7 > 6$. Thus, the optimal answer is `3` entries with distortion `6`.