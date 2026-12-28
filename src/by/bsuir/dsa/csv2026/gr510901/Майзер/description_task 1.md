# Minimum Log Upload Rate

## Context

Every server runs a log collection agent. Applications send events to the agent, which stores them in an in-memory buffer and continuously uploads the buffer contents to central storage over a network link. The buffer has a limited size: if at some moment the data does not fit, the agent starts dropping events, and part of the logs is lost forever. In networking, this scheme is known as the **leaky bucket** model: data arrives unevenly but leaves at a constant rate.

The operations team wants to stop losing logs and is considering two options:

1. Keep the buffer of $B$ bytes and widen the link. Bandwidth costs money, so they need the **minimum** upload rate at which the buffer never overflows.
2. Keep the current link with rate $R_0$ and give the agent more memory. Then they need the **minimum** buffer size at which nothing is lost.

Both answers must be computed from a real peak-hour traffic recording with up to $2 \cdot 10^5$ events. A naive check of all pairs of events takes $O(N^2)$ time and does not fit into the time limit at this scale.

## Model

The buffer is empty at the start. The agent receives $N$ events: event $i$ arrives at time $t_i$ (in seconds) and has a size of $s_i$ bytes. Events are listed in non-decreasing order of time.

The link uploads data at a constant integer rate of $R$ bytes per second. Let $L$ denote the current buffer fill level.

- Between event arrivals the buffer drains continuously: after $\Delta t$ seconds the fill level becomes $\max(0,\; L - R \cdot \Delta t)$.
- An event is added to the buffer instantly and in full: $L \leftarrow L + s_i$. Several events with the same $t_i$ arrive simultaneously, and no uploading happens between them.
- The **peak** is the maximum value of $L$ after adding events over the whole time.

A buffer of capacity $B$ never overflows at rate $R$ if and only if the peak does not exceed $B$. A fill level of $L = B$ is allowed.

Answer two questions:

1. Find the minimum integer $R \ge 0$ at which a buffer of capacity $B$ never overflows. If no such rate exists, the answer is $-1$.
2. Find the minimum buffer capacity at which it never overflows at rate $R_0$. In other words, find the peak at $R = R_0$.

Assumptions: events are not split or compressed, protocol overhead and network latency are ignored, and uploading after the last event does not matter.

## Input format

The first line contains three integers $N$, $B$ and $R_0$: the number of events, the buffer capacity in bytes, and the current link rate in bytes per second.

Each of the next $N$ lines contains two integers $t_i$ and $s_i$: the arrival time of the event in seconds and its size in bytes.

## Output format

Print two lines:

1. the minimum rate $R$ for buffer $B$, or $-1$ if the buffer overflows at any rate;
2. the minimum buffer capacity for rate $R_0$.

## Constraints

- $1 \le N \le 2 \cdot 10^5$
- $1 \le B \le 10^{12}$
- $0 \le R_0 \le 10^{12}$
- $0 \le t_1 \le t_2 \le \dots \le t_N \le 10^9$
- $1 \le s_i \le 10^9$

The total size of all events can reach $2 \cdot 10^{14}$, and the product $R \cdot \Delta t$ can reach $2 \cdot 10^{23}$, which does not fit even into a 64-bit integer. Take this into account in your calculations.

## Examples

**Example 1**

Input:
```
5 10 3
0 6
1 6
3 8
3 2
10 10
```

Output:
```
4
13
```

**Example 2**

Input:
```
3 5 2
0 2
7 3
7 3
```

Output:
```
-1
6
```

## Notes

**Example 1.** With $R = 4$ the fill level changes as follows:

| Time | Before the event | After the event |
|---|---|---|
| $t=0$ | $0$ | $6$ |
| $t=1$ | $\max(0, 6-4)=2$ | $8$ |
| $t=3$ | $\max(0, 8-8)=0$ | $8$, then $10$ |
| $t=10$ | $0$ | $10$ |

The peak is $10 \le B$. With $R = 3$ we get $3 + 6 = 9$ at $t=1$, and $\max(0, 9-6) + 8 + 2 = 13 > 10$ at $t=3$. So the first answer is $4$.

The current link has rate $R_0 = 3$. As just computed, the peak at this rate is $13$, so a 13-byte buffer is enough and no smaller one is. The second answer is $13$.

**Example 2.** At $t=7$, $3 + 3 = 6 > 5$ bytes arrive simultaneously. Nothing can be uploaded between them, so the first answer is $-1$. With $R_0 = 2$ the buffer is empty by $t=7$, and the peak is $6$.