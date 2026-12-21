# Substring Comparison via Hashing

When checking text documents, searching for code duplicates, or analyzing DNA sequences, it is often necessary to quickly compare fragments of different strings with each other. Character-by-character comparison is too slow when handling a large number of queries.

You are given n strings \(s_1, s_2, \ldots, s_n\). You need to answer q queries: do the substrings \(s_i[l_1..r_1]\) and \(s_j[l_2..r_2]\) match?

**Write a program that efficiently answers all queries about the equality of two substrings.**

Character indexing in each string starts from 1. The boundaries l₁, r₁ and l₂, r₂ are inclusive. Substrings are considered equal if they have the same length and match character by character at all positions. To speed up the check, polynomial (rolling) hashing is usually used. To avoid false positives due to hash collisions, it is recommended to use double hashing (two independent moduli and/or bases).

## Input

The first line contains two integers n and q — the number of strings and the number of queries.

The next n lines contain non-empty strings \(s_1, s_2, \ldots, s_n\) consisting of lowercase Latin letters.

The following q lines each describe one query and contain six integers: i, l₁, r₁, j, l₂, r₂.

## Output

For each of the q queries, print `YES` on a separate line if the substrings \(s_i[l_1..r_1]\) and \(s_j[l_2..r_2]\) are equal, and `NO` otherwise.

## Constraints

- 1 ≤ n ≤ 100 000.
- 1 ≤ q ≤ 200 000.
- The total length of all strings \(s_1, \ldots, s_n\) does not exceed 500 000.
- 1 ≤ i, j ≤ n.
- \(1 \le l_1 \le r_1 \le \vert{}s_i\vert{}\) and \(1 \le l_2 \le r_2 \le \vert{}s_j\vert{}\), where \(\vert{}s_k\vert{}\) is the length of the k-th string.
- Time limit — 2 seconds, memory limit — 256 MiB. Use 64-bit integers to compute hashes without overflow.

## Example 1

### Input

```text
2 3
abacaba
cabaaba
1 4 7 2 1 4
1 1 3 2 5 7
1 1 2 2 1 2
```

### Output

```text
YES
YES
NO
```

Let's examine the first query: \(s_1[4..7]\) and \(s_2[1..4]\) are compared.

| Substring index | 1 | 2 | 3 | 4 |
|---|---|---|---|---|
| \(s_1[4..7]\) | `c` | `a` | `b` | `a` |
| \(s_2[1..4]\) | `c` | `a` | `b` | `a` |

Both substrings are equal to `caba`, so the answer is `YES`.

In the second query, the substrings \(s_1[1..3]\) and \(s_2[5..7]\) are both equal to `aba`, so the answer is also `YES`.

In the third query, \(s_1[1..2] =\) `ab`, while \(s_2[1..2] =\) `ca`. They do not match, so we print `NO`.

## Example 2

### Input

```text
1 2
aaaaa
1 1 3 1 3 5
1 1 2 1 1 3
```

### Output

```text
YES
NO
```

In the first query, two fragments of the same string are compared: $s_1[1..3] =$ `aaa` and $s_1[3..5] =$ `aaa`. They are equal. In the second query, the lengths of the substrings differ ($2 \ne 3$), so they are definitely not equal.
