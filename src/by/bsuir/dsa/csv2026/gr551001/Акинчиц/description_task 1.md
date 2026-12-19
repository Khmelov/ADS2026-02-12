# Optimal Log Stream Compression

## Problem Context

A telemetry service transmits a normalized log stream over a costly cross-region link, represented as a string $S$ of length $N$ over lowercase English letters (encoded event tokens). Similar to industrial compressors such as LZ77/Zopfli, the encoder scans $S$ from left to right and emits instructions of two types:

1. **Literal:** emit the next character $S[i]$ directly at cost $A$ and advance the position by $1$.
2. **Back-reference:** reference a substring of length $L \ge 1$ that **appears completely inside the already encoded prefix** $S[0 \dots i-1]$, paying a fixed token header cost $B$ and advancing by $L$.

A standard greedy LZ77 parser always picks the longest match at the current position. However, when $B > A$, greedy parsing can be suboptimal: taking a short match at position $i$ may consume the beginning of a much longer match starting at $i + 1$. For lengths up to $N = 5000$, exponential search ($O(2^N)$) and naive $O(N^3)$ substring checks exceed the time limit.

Find the minimum total cost to encode the entire string $S$.

## Formal Model and Assumptions

Assume $S$ is $0$-indexed. Once prefix $S[0 \dots i - 1]$ ($0 \le i < N$) has been encoded:

- a **literal** advances from $i$ to $i + 1$ at cost $A$;
- a **back-reference** of length $L \ge 1$ ($i + L \le N$) is valid whenever there exists an index $j \ge 0$ such that the **source lies entirely before $i$** ($j + L \le i$) and $S[j \dots j + L - 1] = S[i \dots i + L - 1]$; it advances from $i$ to $i + L$ at cost $B$ (self-overlapping copies are disallowed).

## Input Format

The first line contains three integers $N$, $A$, and $B$ ($1 \le N \le 5000$, $1 \le A, B \le 10^9$) — the string length, literal cost, and back-reference cost.

The second line contains the string $S$ of length $N$ consisting of lowercase English letters `a`–`z`.

## Output Format

Print a single integer — the minimum total cost to encode $S$.

## Constraints

- Time limit: $2.0$ s, memory limit: $256$ MB
- $1 \le N \le 5000$, $1 \le A, B \le 10^9$
- Total cost can reach $5 \cdot 10^{12}$, so use 64-bit integers (`long` in Java).

## Examples

### Example 1

**Input:**
```text
12 1 3
xababcdxabcd
```

**Output:**
```text
11
```

**Explanation:**  
Prefix `xababcd` (indices $0 \dots 6$) is encoded with 7 literals for cost $7$ (matches of length $\le 2$ cost more than literals). At position $7$ (remaining suffix `xabcd`):
- greedy parsing picks the longest match `xab` (length $3$, cost $3$) followed by 2 literals `cd`, giving $7 + 3 + 2 = 12$;
- optimal parsing emits literal `x` for $1$, then copies `abcd` from indices $3 \dots 6$ via one back-reference for $3$, giving $7 + 1 + 3 = 11$.

### Example 2

**Input:**
```text
8 1 3
aaaaaaaa
```

**Output:**
```text
7
```

**Explanation:**  
The first $4$ `'a'` characters are emitted as literals (cost $4$), and the remaining $4$ characters are copied in one non-overlapping back-reference from $S[0 \dots 3]$ at cost $3$, totaling $4 + 3 = 7$.
