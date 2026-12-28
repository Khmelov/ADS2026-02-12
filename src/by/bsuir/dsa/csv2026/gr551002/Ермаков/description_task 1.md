# Resuming a Download by Missing Ranges

## Context

A download manager fetches a large file (a disk image, a backup archive) in parts over several threads, requesting byte ranges as in the HTTP `Range` header. Every successfully written part is recorded in a journal.

After a dropped connection and a restart, only the data that is not yet on disk should be requested. Parts appear in the journal in order of completion, not by offset. Because of retries they may overlap and repeat.

Marking every byte in an array is impossible: the file size reaches $10^{12}$ bytes. You need to build the minimal list of missing ranges, working only with their boundaries.

## Model

The file consists of $S$ bytes numbered from $0$ to $S-1$. You are given $N$ journal records. A record $(l_i, r_i)$ means that all bytes numbered from $l_i$ to $r_i$ **inclusive** have been received.

A byte is received if it belongs to at least one record. Output all **maximal** contiguous ranges of bytes that were not received, that is, ranges that cannot be extended to the left or to the right.

**Assumptions.** All journal records are reliable and lie entirely inside the file; checksum verification is not modelled.

## Input Format

The first line contains two integers $S$ and $N$.

Each of the next $N$ lines contains two integers $l_i$ and $r_i$.

## Output Format

In the first line print two integers $K$ and $M$: the number of missing ranges and the total number of missing bytes.

Then print $K$ lines with two numbers each: the start and the end (inclusive) of a range, in increasing order of start.

If the file has been received completely, print the single line `0 0`.

## Constraints

- $1 \le S \le 10^{12}$
- $0 \le N \le 2 \cdot 10^5$
- $0 \le l_i \le r_i \le S - 1$

Use 64-bit integers.

Time limit: 1 second. Memory limit: 256 MB.

## Example

**Input**

```
100 4
50 69
0 19
60 79
20 29
```

**Output**

```
2 40
30 49
80 99
```

## Note

The records $[0, 19]$ and $[20, 29]$ touch, so there is no gap between them. The records $[50, 69]$ and $[60, 79]$ overlap and together cover $[50, 79]$. The ranges $[30, 49]$ and $[80, 99]$ were not received, $40$ bytes in total.