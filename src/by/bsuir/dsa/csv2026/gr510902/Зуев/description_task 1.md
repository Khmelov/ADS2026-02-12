# Adaptive Compression Traffic Routing

## Engineering Context

In a backup system, a large file (e.g., a database dump) must be delivered from server $1$ to storage server $N$ across $N$ servers and $M$ one-way links.

Sending the raw file over slow links is too slow. Compressing it speeds up transfers, but creates a trade-off:
- **Heterogeneous compute:** Compression and decompression consume CPU time; intermediate relay proxies do not support either operation.
- **Link policies:** Security-inspection links accept **only uncompressed** files, while bandwidth-capped links accept **only compressed** files.

Greedy rules ("always compress at the source") are often suboptimal or hit dead ends. At $N \le 10^5$ and $M \le 2 \cdot 10^5$, quadratic algorithms $O(N^2)$ time out; an $O((N + M) \log(N + M))$ algorithm is required.

## Formal Problem Statement

You are given a directed network of $N$ servers ($1 \dots N$) and $M$ one-way links. The file is either **uncompressed** or **compressed**. Initially it is on server $1$ uncompressed; deliver it to server $N$ uncompressed in minimum total time (ms).

Server $i$ ($1 \le i \le N$) has compression time $c_i$ and decompression time $d_i$ (or $-1$ if unsupported). Link $j$ ($u_j \to v_j$) has uncompressed transfer time $r_j$ and compressed transfer time $z_j$ (or $-1$ if forbidden).

**Rules and Assumptions:**
- Compression/decompression may occur on any server (including $1$ and $N$) any number of times.
- Assume fixed file size and compression ratio ($c_i, d_i, r_j, z_j$ are constants); queuing, packet loss, and CPU load jitter are excluded.
- Already-compressed files cannot be compressed again.
- Cycles, disconnected graphs, parallel links, self-loops ($u_j = v_j$), disabled links ($r_j = z_j = -1$), and $0$ ms latencies are allowed.
- Arriving at $N$ compressed does not finish delivery: decompress on $N$ (if $d_N \ge 0$), or route to another server to decompress and return to $N$ uncompressed (for example, when storage $N$ does not support decompression).

## Input & Output Format

**Input:** all input numbers are integers. First line: $N, M$; next $N$ lines: $c_i, d_i$; next $M$ lines: $u_j, v_j, r_j, z_j$.

**Output:** a single integer — minimum total time to reach server $N$ uncompressed, or `-1` if impossible. For $N = 1$, output `0`.

## Constraints

- $1 \le N \le 10^5$, $0 \le M \le 2 \cdot 10^5$, $1 \le u_j, v_j \le N$
- $c_i, d_i, r_j, z_j \in \{-1\} \cup [0, 10^9]$
- The answer may exceed $2^{31} - 1$; use a 64-bit integer (`long` / `long long`).

## Examples

### Example 1
**Input**
```text
4 4
500 200
20 10
-1 -1
-1 15
1 2 30 10
2 3 400 80
3 4 350 70
1 3 420 90
```
**Output:** `215`

*Explanation:* raw $1 \to 2$ ($30$), compress at $2$ ($20$), compressed $2 \to 3 \to 4$ ($80+70$), decompress at $4$ ($15$). Pure raw $1 \to 3 \to 4$ takes $770$; compressing at $1$ takes $675$.

### Example 2
**Input**
```text
4 4
10 10
-1 -1
10 15
-1 -1
1 2 100 5
2 4 20 -1
1 3 100 20
3 4 25 -1
```
**Output:** `70`

*Explanation:* links into $4$ require uncompressed files ($z_j = -1$), and relay $2$ cannot decompress ($d_2 = -1$). Route: compress at $1$ ($10$) $\to$ send to $3$ ($20$) $\to$ decompress ($15$) $\to$ send to $4$ ($25$).