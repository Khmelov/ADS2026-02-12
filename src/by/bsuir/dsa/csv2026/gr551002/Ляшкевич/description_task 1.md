# Masking Secrets in Logs

Before shipping logs to a cybersecurity department, a logging service masks secrets. The security team maintains a list of forbidden fragments (API key prefixes, pieces of tokens); they may overlap or lie inside one another. Every character of a log line that belongs to at least one occurrence of any fragment is replaced with `*`. We need to know how many characters will be masked and how many distinct fragments occurred. Searching for fragments one by one in long logs is too slow.

## Statement

You are given a string $T$ and $K$ pairwise distinct non-empty strings $P_1, \dots, P_K$ of letters `a`-`z`. An *occurrence* of $P_i$ is a pair $(l, r)$ such that $T[l..r] = P_i$. A position $j$ is *masked* if $l \le j \le r$ for some occurrence of some fragment.

Find $M$, the number of masked positions, and $R$, the number of fragments that have at least one occurrence in $T$.

## Input Format

The first line contains $K$, the next $K$ lines contain the fragments, and the last line contains the string $T$.

## Output Format

Two numbers, $M$ and $R$, each on its own line.

## Constraints

$1 \le K \le 10^5$, $\sum |P_i| \le 5 \cdot 10^5$, $1 \le |T| \le 10^6$. Time limit is 1 s, memory limit is 256 MB.

## Example

**Input**

```
6
apikey
key
tokenok
enok
okq
zzz
xapikeyqtokenokq
```

**Output**

```
14
5
```

Occurrences: `apikey` is $[2, 7]$, `key` is $[5, 7]$, `tokenok` is $[9, 15]$, `enok` is $[12, 15]$, `okq` is $[14, 16]$. Positions $2$ – $7$ and $9$ – $16$ are masked, so $M = 14$. The fragment `zzz` does not occur, so $R = 5$.