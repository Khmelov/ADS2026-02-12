# Splitting Logs into Batches with Minimal Peak

An agent collects a journal of $n$ records and sends it to a server in at most $k$ requests. The order of records must not change, so each request contains **consecutive** records. The size of the $i$-th record is $s_i$ bytes. Every request also carries a service header of $H$ bytes, so the cost of a request is $H$ plus the sum of the sizes of its records.

The requests are sent in parallel, so the total time is determined by the heaviest one. Split the journal into at most $k$ requests so that the maximum request cost is as small as possible.

## Input

The first line: $n$, $k$, $H$.
The second line: $s_1, s_2, \dots, s_n$.

## Output

One number: the smallest possible cost of the heaviest request.

## Constraints

- $1 \le k \le n \le 1000$
- $0 \le H \le 10^9$
- $1 \le s_i \le 10^9$

The answer may not fit into 32 bits, use 64-bit integers.

## Example

Input:

```
5 2 10
7 2 5 10 8
```

Output:

```
28
```

Explanation: splitting into $[7, 2, 5]$ and $[10, 8]$ gives costs $10 + 14 = 24$ and $10 + 18 = 28$, the maximum is $28$. Every other split into two parts gives at least $33$.