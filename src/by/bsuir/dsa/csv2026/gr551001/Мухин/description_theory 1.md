# Polynomial String Hashing

Hashing is a technique that maps data to numerical values, allowing objects to be compared efficiently.

Polynomial hashing is commonly used in string processing. It allows substrings to be compared efficiently without examining every character.

## Polynomial Hash

Assign an integer from $1$ to $26$ to each lowercase English letter.

For a string $s$ of length $n$, define its polynomial hash as

$$
H(s) = \left(\sum_{i=1}^{n} a_i p^{i-1}\right) \bmod M,
$$

where:

- $a_i$ is the numerical code of the character $s_i$;
- $p$ is the hashing base;
- $M$ is a large prime number.

For example, when $p = 31$, the hash of the string `abc` is

$$
H(\text{abc}) = 1 + 2 \cdot 31 + 3 \cdot 31^2 = 2946,
$$

provided that $M > 2946$.

Identical strings always have identical hashes. However, different strings may also produce the same hash. This phenomenon is called a **collision**.

To reduce the probability of collisions, we can use two independent hashes with different prime moduli and randomly chosen bases.

## Substring Hashing

To compute substring hashes efficiently, we can use an array of prefix hashes:

$$
P_i = \left(\sum_{j=1}^{i} a_j p^{j-1}\right) \bmod M.
$$

Let $P_0 = 0$.

The weighted sum of a substring with boundaries $l$ and $r$ can then be computed in $O(1)$ time:

$$
F(l,r) = (P_r - P_{l-1}) \bmod M.
$$

Before comparing substrings starting at different positions, we need to align the exponents of the hashing base.

## Checking Palindromes

A string is a palindrome if it is equal to its reversed version.

We will maintain two types of weighted sums, corresponding to the forward and reverse orders of the characters.

The forward hash of a substring is

$$
F(l,r) = \left(\sum_{i=l}^{r} a_i p^{i-1}\right) \bmod M.
$$

The reverse hash of a substring is

$$
R(l,r) = \left(\sum_{i=l}^{r} a_i p^{n-i}\right) \bmod M.
$$

The smallest exponent in the forward hash is $l-1$, while the smallest exponent in the reverse hash is $n-r$.

To align the exponents, we check whether

$$
F(l,r) \cdot p^{n-r}
\equiv
R(l,r) \cdot p^{l-1}
\pmod M.
$$

If the equality holds, the substring is a palindrome with high probability. Otherwise, the substring is guaranteed to be non-palindromic.

## Handling Updates

Changing a single character may require recomputing $O(n)$ prefix hashes.

To process updates efficiently, we can use two Fenwick trees.

The first tree stores the values

$$
A_i = a_i p^{i-1} \bmod M.
$$

The second tree stores the values

$$
B_i = a_i p^{n-i} \bmod M.
$$

A Fenwick tree supports two operations in $O(\log n)$ time:

- updating a single element;
- computing the sum over an arbitrary range.

When replacing the character at position $i$, we calculate the difference between the new and old character codes:

$$
\Delta = a_i^{new} - a_i^{old}.
$$

We add the following value at position $i$ in the first tree:

$$
\Delta \cdot p^{i-1} \bmod M.
$$

In the second tree, we add

$$
\Delta \cdot p^{n-i} \bmod M.
$$

All arithmetic operations are performed modulo $M$. Negative remainders must be normalized to the range from $0$ to $M-1$.

The powers of the hashing base $p$ can be precomputed in $O(n)$ time.

## Complexity

When building the Fenwick trees using successive additions, we obtain the following complexity:

- Preprocessing — $O(n \log n)$.
- Character update — $O(\log n)$.
- Palindrome query — $O(\log n)$.
- Total time complexity — $O((n+q)\log n)$.
- Auxiliary space — $O(n)$.

Double hashing preserves the asymptotic complexity of the algorithm while significantly reducing the probability of collisions.