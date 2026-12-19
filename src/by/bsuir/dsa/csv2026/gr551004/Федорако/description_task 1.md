# Range Mask Inversion in Checksum Stream

## Context and Problem Statement

A network gateway processes a stream of \(N\) packets, each associated with a 32-bit checksum word. During encoding, bits of checksums may be inverted using 32-bit masks. The gateway also periodically verifies integrity by requesting the XOR-sum of checksums over a given range of packets.

With up to \(N = 2 \cdot 10^5\) packets and \(Q = 2 \cdot 10^5\) operations, naive range application in \(O(NQ)\) time causes a timeout. An efficient data structure supporting range bitwise operations and aggregate queries in \(O(\log N)\) is required.

Initially, checksums are \(a_1, a_2, \dots, a_N\). Queries of two types arrive:
- **Type 1** (`1 l r m`): invert bits specified by the 32-bit mask \(m\) in every packet \(i \in [l, r]\), i.e., \(a_i \leftarrow a_i \oplus m\).
- **Type 2** (`2 l r`): output the XOR-sum of current checksums over \([l, r]\), i.e., \(\bigoplus_{i=l}^{r} a_i\).

## Input Format

- The first line contains two integers \(N\) and \(Q\) (\(1 \le N, Q \le 2 \cdot 10^5\)).
- The second line contains \(N\) integers \(a_1, \dots, a_N\) (\(0 \le a_i < 2^{32}\)). Use 64-bit integer types (`int64_t` / `long` in C++, Python `int`).
- The next \(Q\) lines contain queries:
  - `1 l r m` — apply mask \(m\) to packets \(l \dots r\) (\(1 \le l \le r \le N\), \(0 \le m < 2^{32}\));
  - `2 l r` — query the XOR-sum over \(l \dots r\) (\(1 \le l \le r \le N\)).

## Output Format

For each Type 2 query, output a single integer on a separate line — the current XOR-sum over \([l, r]\) in decimal representation (no leading zeros).

## Constraints

- \(1 \le N, Q \le 2 \cdot 10^5\)
- \(0 \le a_i, m < 2^{32}\)
- \(1 \le l \le r \le N\)
- Bit positions in masks are numbered 0 to 31.
- Time limit: 2 seconds, memory limit: 256 MB.