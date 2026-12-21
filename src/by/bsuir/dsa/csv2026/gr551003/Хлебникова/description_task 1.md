# Repeated Blocks in a Log

In a service that handles millions of requests per day, the event log quickly becomes too large to read by eye. Before analysis, every log message is replaced with a *template identifier*: messages that are identical up to concrete values ("request to host … timed out", "retry #…") get the same identifier. As a result, the log turns into a sequence of $N$ integers $a_1, a_2, \dots, a_N$ in the order in which the events occurred.

In such a sequence, whole chains of events repeat many times. A typical example is the cycle "request → timeout → retry → reconnect" when a neighbouring service degrades. To compress the log and make incident analysis easier, a repeating chain is replaced with a single record of the form "block $\times\ k$". The longer the block, the larger the saving, so we need to find the **longest block of consecutive events that occurs in the log at least $k$ times, with the occurrences not overlapping each other**.

The naive approach (for every length, compare all pairs of positions) takes $O(N^3)$ time and, even when improved, does not fit the limits for $N = 2 \cdot 10^5$. An algorithm of order $O(N \log N)$ is required.

We assume that:

- the log has already been parsed and the events are ordered by time;
- two events are considered identical if and only if their identifiers are equal; no other meaning of the numbers $a_i$ is used.

## Formal Statement

You are given a sequence $a_1, a_2, \dots, a_N$ and an integer $k \ge 2$.

- A *block of length $L$ starting at position $i$* is the sequence $B(i, L) = (a_i, a_{i+1}, \dots, a_{i+L-1})$, where $1 \le i \le N - L + 1$.
- An *occurrence* of a block $B$ of length $L$ is any position $j$ such that $B(j, L) = B$.
- Two occurrences $i < j$ of a block of length $L$ *do not overlap* if $j \ge i + L$.
- A block is *suitable* if it has $k$ pairwise non-overlapping occurrences.

Find the maximum length $L$ of a suitable block. If there are several suitable blocks of length $L$, choose the one whose leftmost occurrence in the log has the smallest position $p$ (distinct blocks of the same length cannot have the same $p$, so the choice is unique).

## Input Format

The first line contains two integers $N$ and $k$ — the length of the log and the required number of occurrences.

The second line contains $N$ integers $a_1, a_2, \dots, a_N$ — the event identifiers.

## Output Format

If there is no suitable block, print a single number `0`.

Otherwise, print two integers separated by a space: the length $L$ of the longest suitable block and the position $p$ (numbering starts from $1$) of its leftmost occurrence.

## Constraints

$$
2 \le N \le 2 \cdot 10^5, \qquad 2 \le k \le N, \qquad 1 \le a_i \le 10^9.
$$

Time limit: 3 seconds. Memory limit: 256 MB.

## Examples

### Example 1

**Input**

```
10 2
4 1 2 3 9 1 2 3 7 5
```

**Output**

```
3 2
```

The block $(1, 2, 3)$ of length $3$ occurs at positions $2$ and $6$, and the occurrences do not overlap. There is no block of length $4$ with two occurrences.

### Example 2

**Input**

```
11 2
3 1 1 1 1 1 2 1 1 6 4
```

**Output**

```
2 2
```

The block $(1, 1)$ occurs at positions $2, 3, 4, 5, 8$. The occurrences at positions $2$ and $4$ do not overlap ($4 \ge 2 + 2$), so the block is suitable. The block $(1, 1, 1)$ occurs at positions $2, 3, 4$, but any two of them overlap, so it is not suitable.

### Example 3

**Input**

```
11 2
9 8 1 2 9 8 7 1 2 6 4
```

**Output**

```
2 1
```

Both blocks of length $2$ are suitable: $(9, 8)$ with occurrences at positions $1$ and $5$, and $(1, 2)$ with occurrences at positions $3$ and $8$. There are no blocks of length $3$. The block whose leftmost occurrence has the smallest position is chosen, that is, $(9, 8)$ and $p = 1$.

### Example 4

**Input**

```
12 2
101 17 42 8 63 5 99 23 71 36 14 88
```

**Output**

```
0
```

All events are distinct, so there are no repeated blocks.