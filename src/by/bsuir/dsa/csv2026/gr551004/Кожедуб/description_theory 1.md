## Theoretical Background

To solve this problem efficiently, we combine **polynomial rolling hashing** and **hash tables** (`HashSet` / `std::unordered_set` / `set`).

### 1. Polynomial Rolling Hash
To compare substrings in $O(1)$ time, a string $S$ of length $L$ is mapped to an integer (hash) using the formula:
$$H(S) = \left( \sum_{i=0}^{L-1} S[i] \cdot P^i \right) \bmod M$$
where $P$ is a prime base (typically larger than the alphabet size, e.g., $P = 37$), and $M$ is a large prime modulus (e.g., $10^9 + 7$ or $10^9 + 9$) to minimize hash collisions.

### 2. Handling Cyclic Shifts
To easily access all cyclic shifts of a string $S$ of length $L$, we concatenate the string with itself: $T = S + S$. Every substring of $T$ of length $L$ starting at index $i$ ($0 \le i < L$) represents a valid cyclic shift of $S$.

### 3. Canonical Representative (Normalization)
For all cyclic shifts of a string to map to the exact same key in a hash table, we must define a **canonical form** (such as the minimum hash among all possible shifts):
1. For each input string $S$ of length $L$, compute the prefix hashes of $S + S$ in $O(L)$ time.
2. Slide a window of length $L$ across all $L$ starting positions and compute the hash of each cyclic shift in $O(1)$ time.
3. Find the **minimum** (or maximum) hash value among all shifts of the current string. This value is guaranteed to be identical for all cyclically equivalent strings.
4. Insert this canonical hash into a hash set. The final size of the hash set is the answer.

*Note:* To prevent hash collisions on large datasets, it is best practice to use **double hashing** (computing a pair of hashes using two distinct moduli $M_1$ and $M_2$). The overall time complexity of this approach is $O(N \cdot L)$.