# Minimum Cloud Autoscaling Cost

## Context

A cloud service runs on stateless workers (Kubernetes pods / warm containers). The minimum required workers $d_1, \ldots, d_N$ are known for the next $N$ one-minute intervals.

Before minute $1$ the cluster has $0$ workers ($x_0 = 0$), so scaling to $x_1$ in minute $1$ incurs $x_1$ cold starts. After minute $N$ all workers are gracefully drained ($x_{N+1} = 0$), incurring $x_N$ shutdowns. For each minute $i$, the orchestrator picks an integer $x_i \ge d_i$ and pays:

- spinning up one new worker: $C_{\text{up}}$;
- running one worker for one minute (even if idle when $x_i > d_i$): $C_{\text{run}}$;
- gracefully stopping one worker: $C_{\text{down}}$.

A naive autoscaler ($x_i = d_i$) causes *thrashing*. Direct DP over worker counts takes $O(N \cdot \max d_i)$ and fails for $d_i \le 10^9$. Even under level decomposition, scanning levels up to $10^9$ is infeasible; a sliding-window heuristic ("peaks within $K$ minutes") fails when peaks are too far apart; and greedy "bridge the largest-saving dip first" gets tangled when a wider dip overlaps nested steps.

Find the minimum total cost over all $N$ minutes.

## Formal Statement

Given integers $N$, $C_{\text{up}}$, $C_{\text{run}}$, $C_{\text{down}}$ and $d_1, \ldots, d_N$, choose integers $x_1, \ldots, x_N \ge d_i$ (with $x_0 = x_{N+1} = 0$) minimizing:

$$
\text{Cost}(x) = \sum_{i=1}^{N} C_{\text{run}} x_i + \sum_{i=1}^{N+1} \Big( C_{\text{up}} \max(0, x_i - x_{i-1}) + C_{\text{down}} \max(0, x_{i-1} - x_i) \Big).
$$

## Input Format

First line: four integers $N$, $C_{\text{up}}$, $C_{\text{run}}$, $C_{\text{down}}$.

Second line: $N$ integers $d_1, d_2, \ldots, d_N$.

## Output Format

Print a single integer — the minimum possible total cost.

## Constraints

$$
1 \le N \le 2 \cdot 10^5, \qquad 0 \le d_i \le 10^9, \qquad 0 \le C_{\text{up}}, C_{\text{run}}, C_{\text{down}} \le 10^4.
$$

The answer never exceeds $4 \cdot 10^{18}$, so it never overflows a 64-bit signed integer (`long` / `long long`, max $\approx 9.22 \cdot 10^{18}$), while 32-bit `int` is insufficient.

## Example

**Input**
```text
7 5 2 3
4 1 1 4 2 5 1
```

**Output**
```text
92
```

## Explanation

Restarting one worker costs $C_{\text{up}} + C_{\text{down}} = 8$; running it costs $C_{\text{run}} = 2$ per minute.

Matching demand ($x = [4, 1, 1, 4, 2, 5, 1]$) costs: running $2 \cdot 18 = 36$, startups ($4$ initially $+ 3 + 3 = 10$): $50$, shutdowns ($3 + 2 + 4 + 1$ at the end $= 10$): $30$, total $116$.

Bridging $[1, 1]$ ($2 \cdot 2 = 4 < 8$) and $[2]$ ($1 \cdot 2 = 2 < 8$) gives $x = [4, 4, 4, 4, 4, 5, 1]$: running $52$, startups ($4 + 1 = 5$): $25$, shutdowns ($4 + 1 = 5$): $15$, total $92$.