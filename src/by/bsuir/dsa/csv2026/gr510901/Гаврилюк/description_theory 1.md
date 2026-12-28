# Parallel Log Processing: Minimizing the Slowest Worker's Time

## Problem Description
In a data center, an analytics service processes massive text logs daily. To speed up the analysis, an engineering block of $N$ log lines must be distributed among $K$ parallel workers.

Each log line has a specific size in bytes. Workers process lines strictly sequentially. You are only allowed to assign contiguous blocks of lines to a worker (you cannot split a single line between two workers). Some workers may remain idle (receive $0$ lines) if $K > N$.

A worker's execution time is proportional to the total size of the lines assigned to it. To optimize the total batch execution time (which is determined by the slowest worker), you need to split the log into contiguous segments such that the maximum total size of lines assigned to a single worker is minimized.

## Input Format
- The first line contains two integers $N$ and $K$ ($1 \le N \le 10^5$, $1 \le K \le N$) — the number of lines in the log and the number of workers.
- The second line contains $N$ integers $A_i$ ($1 \le A_i \le 10^9$) — the size of the $i$-th line in bytes.

## Output Format
Output a single integer — the minimum possible value of the maximum total size of lines assigned to a single worker under an optimal partition.

## Constraints
- It is guaranteed that the sum of all $A_i$ does not exceed $10^{14}$. 
- Use 64-bit integer types (e.g., `long long` in C++, `long` in Java; in Python, `int` supports large values automatically).
- **Time limit:** 1.0s
- **Memory limit:** 256 MB
## Examples

**Input:**

4 2

2 4 5 7

**Output:**

11

*Explanation:* The optimal partition for $K=2$: the first worker takes `[2, 4, 5]` (sum $11$), the second takes `[7]` (sum $7$). The maximum is $11$. If partitioned as `[2, 4]` and `[5, 7]`, the maximum would be $12$.
