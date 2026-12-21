# Range Mask Inversion in Checksum Stream

## Context and Problem Statement

A network gateway processes a stream of $N$ packets, each associated with a 32-bit checksum word. During encoding, bits of checksums may be inverted using 32-bit masks. The gateway also periodically verifies integrity by requesting the XOR-sum of checksums over a given range of packets.

With up to $N = 2 \cdot 10^5$ packets and $Q = 2 \cdot 10^5$ operations, naive range application in $O(NQ)$ time causes a timeout. An efficient data structure supporting range bitwise operations and aggregate queries in $O(\log N)$ is required.

Initially, checksums are $a_1, a_2, \dots, a_N$. Queries of two types arrive:

- **Type 1** (`1 l r m`): invert bits specified by the 32-bit mask $m$ in every packet $i \in [l, r]$, i.e., $a_i \leftarrow a_i \oplus m$.
- **Type 2** (`2 l r`): output the XOR-sum of current checksums over $[l, r]$, i.e., $\bigoplus_{i=l}^{r} a_i$.

## Input Format

All input data is provided on a single line separated by spaces (no line breaks).

The first two integers are $N$ and $Q$ ($1 \le N, Q \le 2 \cdot 10^5$).  
Then $N$ integers $a_1, \dots, a_N$ ($0 \le a_i < 2^{32}$).  
Then $Q$ queries follow, each occupying:
- for Type 1: four integers `1 l r m`;
- for Type 2: three integers `2 l r`.

Token order: $N, Q, a_1, \dots, a_N$, then $Q$ query token groups consecutively.

Example input (single line):
`3 3 1 2 3 2 1 3 1 1 2 1 2 1 3`

## Output Format

For each Type 2 query, output the result on a single line separated by spaces (no line breaks) — the current XOR-sum over $[l, r]$ in decimal representation (no leading zeros).

Example output (single line):
`0 0`

## Constraints

- $1 \le N, Q \le 2 \cdot 10^5$
- $0 \le a_i, m < 2^{32}$
- $1 \le l \le r \le N$
- Bit positions in masks are numbered 0 to 31.
- Time limit: 2 seconds, memory limit: 256 MB.