# Longest Reusable Block in Incremental Backup

## Engineering Context

In incremental backup systems (`rsync`, `BorgBackup`, `ZFS send`), a disk snapshot is a sequence of $4\text{ KB}$ pages represented by integer block fingerprints. The server stores base snapshot $A$ ($N$ blocks); the client built new snapshot $B$ ($M$ blocks). Insertions/deletions near the start or middle cause an **offset shift**, breaking $a_i = b_i$ comparisons. To emit the largest `COPY(posA, posB, L)` directive without resending intact data, we must find the **longest common contiguous subarray** of $A$ and $B$.

At $N, M \sim 10^5$, brute force $O(N M \min(N, M))$ and DP $O(N M)$ ($\approx 10^{10}$ ops, $\approx 40\text{ GB}$ RAM) cause TLE/OOM. An $O((N+M)\log\min(N,M))$ or $O(N+M)$ algorithm with $O(N+M)$ memory is needed.

**Assumptions:** $N, M \ge 1$; $a_i = b_j$ guarantees bit-identical pages; only the single longest common block is required.

## Formal Statement

Given arrays $A = [a_0, \dots, a_{N-1}]$ and $B = [b_0, \dots, b_{M-1}]$, find the maximum $L \ge 0$ and $0$-based $\text{posA} \in [0, N-L]$, $\text{posB} \in [0, M-L]$ such that:

$$a_{\text{posA} + k} = b_{\text{posB} + k} \quad \forall k \in \{0, \dots, L - 1\}.$$

For ties at $L > 0$, choose the lexicographically smallest $(\text{posA}, \text{posB})$ (min $\text{posA}$, then min $\text{posB}$). If $L = 0$, print `0 -1 -1`.

## Input, Output & Constraints

- **Input:** line 1 — $N, M$; line 2 — $a_0 \dots a_{N-1}$; line 3 — $b_0 \dots b_{M-1}$.
- **Output:** `L posA posB`.
- **Constraints:** $1 \le N, M \le 10^5$, $1 \le a_i, b_j \le 10^9$. Limits: $2\text{ s}$, $256\text{ MB}$. Use $64$-bit `long` ($h \cdot B \sim 10^{18}$).

## Examples

**1. Offset shift**
```text
8 9
101 202 303 404 505 606 707 808
999 303 404 505 606 111 202 303 404
```
Output: `4 2 1` (`[303, 404, 505, 606]` shifted from `2` to `1`).

**2. Tie-breaking**
```text
8 8
10 20 30 40 50 60 10 20
50 60 99 10 20 77 10 20
```
Output: `2 0 3` (`[50, 60]` gives $(4, 0)$, `[10, 20]` gives $(0, 3), (0, 6), (6, 3), (6, 6)$; $(0, 3)$ wins).

**3. No match**
```text
5 4
10 20 30 40 50
15 25 35 45
```
Output: `0 -1 -1`.