# Channel Bandwidth

## Context

A company replicates a database transaction log to a backup data center. The log consists of $N$ segments, and the $i$-th segment has a size of $s_i$ megabytes. Segments must be transferred strictly in order, and a segment cannot be split between two transfer windows: it is sent as a whole.

Data may be transferred only during $K$ nightly maintenance windows, each lasting $T$ minutes. Not all windows have to be used. The network channel is leased at a constant integer speed of $v$ MB/min, and the higher the speed, the more expensive the tariff. The maximum speed allowed by the contract is $V$ MB/min.

We need to choose the minimum speed at which the whole log can be transferred.

## Formalization

During one window at speed $v$ at most $v \cdot T$ megabytes can be transferred. The segments are split into at most $K$ groups of consecutive segments (in order, without gaps), and the total size of each group must not exceed $v \cdot T$.

Find the smallest integer $v$, $1 \le v \le V$, for which such a split exists. If the log cannot be transferred even at speed $V$, print $-1$.

## Input Format

The first line contains four integers $N$, $K$, $T$, $V$.

The second line contains $N$ integers $s_1, s_2, \dots, s_N$.

## Output Format

Print one integer: the minimum speed $v$, or $-1$ if no suitable speed exists.

## Constraints

- $1 \le N \le 2 \cdot 10^5$
- $1 \le K \le N$
- $1 \le T \le 10^4$
- $1 \le V \le 10^{14}$
- $1 \le s_i \le 10^9$
- Time limit: 1 second, memory limit: 256 MB.

The total size reaches $2 \cdot 10^{14}$ and the product $v \cdot T$ reaches $10^{18}$, so all computations must use 64-bit types.

## Example

**Input**

```
8 3 10 100
40 70 30 50 90 20 60 80
```

**Output**

```
16
```

## Example Explanation

At $v = 16$ one window holds $16 \cdot 10 = 160$ MB. The segments can be split into three groups:

| Window | Segments | Sum |
|--------|----------|-----|
| 1 | 40, 70, 30 | 140 |
| 2 | 50, 90, 20 | 160 |
| 3 | 60, 80 | 140 |

At $v = 15$ a window holds 150 MB. Greedy filling gives the groups $(40, 70, 30)$, $(50, 90)$, $(20, 60)$, $(80)$: four windows, while only three are available. So $v = 15$ is not enough, and the answer is 16.
