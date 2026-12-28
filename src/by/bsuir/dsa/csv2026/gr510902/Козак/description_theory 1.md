## Sparse Table

A sparse table is a data structure that efficiently answers range queries on an immutable array.

It can be used to find the minimum, maximum, greatest common divisor (GCD), and other suitable aggregate values.

### 1. Reducing the Problem to Range GCD Queries

Consider an array of time differences between consecutive events:

$$
a_i = t_{i+1} - t_i.
$$

For every event in the selected segment to lie on the recording grid, each time difference between consecutive events must be divisible by the recording interval $d$.

Therefore, the largest valid recording interval is the greatest common divisor of all time differences within the selected segment:

$$
d = \gcd(a_l, a_{l+1}, \ldots, a_{r-1}).
$$

For example, consider the timestamps

$$
[100, 140, 200, 240, 300].
$$

The corresponding array of time differences is

$$
[40, 60, 40, 60].
$$

For the entire segment, we obtain

$$
\gcd(40, 60, 40, 60) = 20.
$$

Notice that there are exactly $r-l$ time differences between events with indices $l$ and $r$.

### 2. Building the Sparse Table

We store the GCD of every contiguous block whose length is a power of two.

Let $st[k][i]$ denote the GCD of a block of length $2^k$ starting at index $i$:

$$
st[k][i] =
\gcd(a_i, \ldots, a_{i+2^k-1}).
$$

The first level contains individual array elements:

$$
st[0][i] = a_i.
$$

Each subsequent level is constructed by combining two adjacent blocks from the previous level:

$$
st[k][i] =
\gcd\left(
st[k-1][i],
st[k-1][i+2^{k-1}]
\right).
$$

This allows us to precompute the answers for blocks of lengths $1, 2, 4, 8, \ldots$

### 3. Processing a Query

For a query covering events $[l,r]$, we need to find the GCD of the time differences in the half-open interval $[l,r)$.

Calculate the number of time differences and the exponent of the largest power of two that does not exceed this number:

$$
len = r-l,
$$

$$
k = \lfloor \log_2 len \rfloor.
$$

Select two blocks of length $2^k$. The first starts at the left boundary, and the second ends at the right boundary of the requested range of time differences.

The answer is calculated using the formula

$$
ans = \gcd\left(
st[k][l],
st[k][r-2^k]
\right).
$$

These two blocks cover the entire requested range and may overlap.

### 4. Why Is Overlapping Allowed?

The GCD operation has the following properties:

- Associativity — $\gcd(a,\gcd(b,c))=\gcd(\gcd(a,b),c)$.
- Commutativity — $\gcd(a,b)=\gcd(b,a)$.
- Idempotence — $\gcd(a,a)=a$.

Because of idempotence, processing the same elements more than once in overlapping blocks does not change the result.

### 5. Complexity

| Operation | Complexity |
| --- | --- |
| Building the array of differences | $O(N)$ |
| Building the sparse table | $O(N\log N)$ GCD operations |
| Processing a single query | $O(1)$ GCD operations |
| Additional memory | $O(N\log N)$ |

The Euclidean algorithm can be used to compute the GCD.

In Java, the value of $\lfloor\log_2 len\rfloor$ for a positive integer can be calculated using `31 - Integer.numberOfLeadingZeros(len)`.

Further reading: [Sparse Table](https://ru.algorithmica.org/cs/range-queries/sparse-table/) (in Russian).