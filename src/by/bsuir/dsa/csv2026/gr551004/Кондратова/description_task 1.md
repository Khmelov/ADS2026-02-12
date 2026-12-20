# Diagnostic Log Snapshot

A monitoring system collects messages from multiple microservices in a shared event log. When an error occurs, a diagnostic report must be generated for developers.

The report size is limited to $B$ bytes. Each entry contains its own payload, while each microservice has a metadata block included only once, regardless of the number of its entries.

Select the maximum number of consecutive entries containing at least one error and fitting within the report size limit.

Enumerating all fragments takes $O(N^2)$ time, which is impractical for large logs.

## Formal Statement

A log contains $N$ entries from $M$ microservices.

Each microservice $j$ has metadata of size $h_j$ bytes.

Entry $i$ has a microservice identifier $s_i$, payload size $b_i$, and error indicator $e_i$.

The size of a contiguous fragment $[l,r]$ is

$$
C(l,r)=\sum_{i=l}^{r}b_i+
\sum_{j\in S(l,r)}h_j,
$$

where $S(l,r)$ is the set of distinct microservices in the fragment.

Find a non-empty fragment satisfying

$$
C(l,r)\leq B,\qquad \sum_{i=l}^{r}e_i\geq1.
$$

Selection criteria in order of priority:

1. Maximum number of entries.
2. Minimum report size.
3. Largest right boundary $r$.

Entries cannot be reordered or skipped. Identical entries represent separate events.

## Input

The first line contains $N$, $M$, and $B$.

The second line contains $M$ metadata sizes $h_j$.

Each of the following $N$ lines contains three integers $s_i$, $b_i$, and $e_i$.

The value $e_i=1$ indicates an error, while $e_i=0$ represents a regular message.

Indexing starts at one.

## Output

Print $l$, $r$, and $C(l,r)$ separated by spaces. Both boundaries are inclusive.

If no valid fragment exists, print `0 0 0`.

## Constraints

- $0\leq N\leq2\cdot10^5$
- $1\leq M\leq2\cdot10^5$
- $1\leq B\leq4\cdot10^{14}$
- $0\leq h_j\leq10^9$
- $1\leq s_i\leq M$
- $1\leq b_i\leq10^9$
- $e_i\in\{0,1\}$

Use 64-bit integers for sums.

Time limit — $3$ seconds. Memory limit — $128$ MiB.

## Example

### Input

```text
5 2 15
4 3
1 4 0
2 3 1
1 2 0
1 3 0
2 6 0
```

### Output

```text
2 4 15
```

## Explanation

Fragment $[2,4]$ contains an error. Its payload size is $3+2+3=8$ bytes, and its metadata size is $4+3=7$ bytes.

The total size is $15$ bytes. No longer fragment fits within the report size limit.