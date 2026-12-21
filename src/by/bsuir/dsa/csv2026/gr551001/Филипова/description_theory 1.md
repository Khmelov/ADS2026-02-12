# Brief Theory

Initially, $n$ strings $s_1, s_2, \ldots, s_n$ are given. A query checks whether two substrings $s_i[l_1..r_1]$ and $s_j[l_2..r_2]$ match character by character. Character-by-character comparison takes up to $O(|s|)$ operations per query. Polynomial hashing turns any string into a number, allowing substring equality checks in $O(1)$ after preprocessing.

A string $s = s_1 s_2 \ldots s_k$ is treated as a number in a positional numeral system with base $p$, and its hash is computed modulo a prime $m$:

$$H(s) = \sum_{t=1}^{k} (s_t \cdot p^{t-1}) \bmod m$$

For each string, an array of prefix hashes $H_{\text{pref}}$ is precomputed, where $H_{\text{pref}}[r]$ is the hash of the prefix of length $r$ and $H_{\text{pref}}[0] = 0$. Powers of the base $p^t \bmod m$ are also precomputed in advance.

To find the hash of an arbitrary substring $s[l..r]$, we subtract the hash of the prefix $s[1..l-1]$, shifted by the substring length, from the hash of the prefix $s[1..r]$:

$$H(l, r) = (H_{\text{pref}}[r] - H_{\text{pref}}[l-1] \cdot p^{r-l+1}) \bmod m$$

When answering a query, we first compare the substring lengths $r_1 - l_1 + 1$ and $r_2 - l_2 + 1$. If the lengths differ, the substrings are not equal. Otherwise, we compute their hashes. To minimize the chance of accidental hash collisions between different strings, double hashing is used: values are computed independently for two different pairs $(p_1, m_1)$ and $(p_2, m_2)$, and the substrings are considered equal only if both pairs match.

## Example from the Problem

Consider the strings $s_1 =$ `abacaba` and $s_2 =$ `cabaaba`. Prefix hash arrays are built in advance for both strings.

The first query `1 4 7 2 1 4` compares $s_1[4..7]$ (`caba`) and $s_2[1..4]$ (`caba`). Both substrings have length $4$. The values $H_1(4, 7)$ and $H_2(1, 4)$ computed by the formula match for both moduli, so `YES` is printed.

The third query `1 1 2 2 1 2` compares $s_1[1..2]$ (`ab`) and $s_2[1..2]$ (`ca`). The lengths match, but the numerical hash values differ, so `NO` is printed. In the second example, the query `1 1 2 1 1 3` is rejected right at the length check ($2 \ne 3$).

## Complexity

Precomputing powers of the base and prefix hashes for all strings takes $O(L)$ time, where $L = \sum_{i=1}^{n} |s_i|$ is the total length of all strings. Answering each query reduces to a few arithmetic operations and takes $O(1)$ time. The overall time complexity is $O(L + q)$. The prefix hash and base power arrays use $O(L)$ memory.

