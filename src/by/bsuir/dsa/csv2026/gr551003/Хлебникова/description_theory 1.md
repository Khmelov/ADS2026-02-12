# Short Theory

## Model

The task reduces to finding the maximum length $L$ for which some block has $k$ non-overlapping occurrences. Two facts make the search fast:

1. If a block of length $L$ is suitable, then some block of length $L - 1$ is suitable as well (monotonicity), so $L$ can be found with **binary search on the answer**.
2. For a fixed length $L$, the check takes a single pass over the log: we compute the hash of every window of length $L$ and, for each hash, greedily count non-overlapping occurrences.

## Monotonicity

**Lemma.** If a block of length $L \ge 1$ has $k$ pairwise non-overlapping occurrences, then its prefix of length $L - 1$ has them too.

**Proof.** Let the occurrences be at positions $i_1 < i_2 < \dots < i_k$ with $i_{t+1} \ge i_t + L$. All occurrences are equal as sequences, so their prefixes of length $L - 1$ are equal too. These prefixes start at the same positions, and $i_{t+1} \ge i_t + L > i_t + (L - 1)$, so they do not overlap either. $\square$

For $L = 0$ the condition holds trivially, so the set of feasible lengths has the form $\{0, 1, \dots, L^*\}$. Moreover, $k$ non-overlapping blocks of length $L$ occupy $kL$ positions, so $L^* \le \lfloor N / k \rfloor \le 10^5$. The binary search runs over $[0, \lfloor N / k \rfloor]$ and performs at most $17$ checks.

## Greedy Counting of Non-Overlapping Occurrences

Suppose a block of length $L$ occurs at positions $j_1 < j_2 < \dots < j_m$. We need to choose as many of them as possible such that neighbouring chosen positions differ by at least $L$. This is the problem of selecting non-overlapping segments of equal length.

**Greedy algorithm.** Take $j_1$, then the first position that is at least (previous $+ L$), and so on.

**Lemma.** The greedy choice is optimal.

**Proof.** Let $g_1 < g_2 < \dots$ be the greedy positions and $i_1 < i_2 < \dots$ the positions of any valid selection. We show by induction that $g_t \le i_t$. Base: $g_1 = j_1 \le i_1$. Step: if $g_t \le i_t$, then $i_{t+1} \ge i_t + L \ge g_t + L$, so $i_{t+1}$ is available to the greedy algorithm at step $t + 1$, hence $g_{t+1} \le i_{t+1}$. Therefore, if a valid selection has $t$ positions, the greedy one has at least $t$. $\square$

The greedy selection always includes the leftmost occurrence $j_1$. This is exactly the position $p$ from the statement.

While sliding the window from left to right, it is enough to store three numbers for each hash: the position of the first occurrence, the number of occurrences counted so far, and the position from which the next occurrence may be counted. A new occurrence $i$ is counted if $i \ge$ this boundary, after which the boundary becomes $i + L$.

## Polynomial Hash of a Window

The hash of a sequence $s_1, \dots, s_m$ modulo $M$ with base $b$ is

$$
H(s_1, \dots, s_m) = \left( \sum_{j=1}^{m} s_j \, b^{\,m - j} \right) \bmod M.
$$

The prefix hashes $P_0 = 0$, $P_i = (P_{i-1} \cdot b + a_i) \bmod M$ are computed in $O(N)$. Then the hash of the window of length $L$ starting at $i$ takes $O(1)$:

$$
H(i, L) = \left( P_{i+L-1} - P_{i-1} \cdot b^{L} \right) \bmod M.
$$

Equal blocks always have equal hashes. The converse holds only with high probability. So a hash can only **merge** two different blocks into one, which inflates a counter and gives a false "yes", but it never gives a false "no".

## Collisions and the Choice of the Modulus

The event when two different blocks have the same hash is called a *collision*. Let us estimate its probability, assuming that hash values are random and uniform in $[0, m)$. For $n$ distinct windows, by the birthday paradox, the expected number of colliding pairs is

$$
\frac{n(n-1)}{2m},
$$

and the probability of at least one collision is about $1 - e^{-n^2 / (2m)}$. This gives the practical rule: to distinguish $n$ values, a safe modulus is of order $10 \cdot n^2$.

In our problem a single check may involve up to $n \approx N = 2 \cdot 10^5$ distinct windows, so the modulus must be of order $10 \cdot N^2 = 4 \cdot 10^{11}$. A single modulus around $10^9$ yields about $\frac{2 \cdot 10^{10}}{10^9} = 20$ collisions per check on average, which is unacceptable. Therefore we take **two moduli** $M_1 = 10^9 + 7$ and $M_2 = 10^9 + 9$ and combine a pair of hashes into one key $x \cdot M_2 + y$. The combined modulus is of order $10^{18}$, and the expected number of collisions per check is about $\frac{2 \cdot 10^{10}}{10^{18}} = 2 \cdot 10^{-8}$.

Additional requirements:

- Both moduli must exceed every value $a_i$ (that is, exceed $10^9$); otherwise different identifiers become equal modulo $M$.
- The bases $b_1$ and $b_2$ are chosen **at random**: then a test cannot be prepared in advance against a particular solution.
- Do not use "modulus" $2^{64}$ (letting `long` overflow without taking a remainder). There is a test against it based on the Thue–Morse sequence: the hash of a Thue–Morse block of sufficient length coincides with the hash of the same block with the two values swapped, for any base. The tests contain such a case (test 10).

A rigorous bound for a pair of different blocks of length $L$ with a random base gives a collision probability of at most $(L - 1) / M$ per modulus (a nonzero polynomial of degree less than $L$ has at most $L - 1$ roots). For long blocks this bound is too pessimistic, so in practice the birthday heuristic described above is used.

## Correctness

- For a fixed length, the hash check never misses an existing block, because equal blocks have equal hashes. Hence the length found is $\ge$ the true answer. With negligible probability a collision can only overestimate it.
- By monotonicity, the binary search finds the maximum length for which the check returns "yes".
- The position $p$ is the minimum, over all suitable blocks of the found length, of their leftmost occurrence. The hash check returns the minimum over the blocks whose counter reached $k$. If there were no collisions, this is exactly the required set.

## Complexity

- One check of length $L$: $O(N)$ on average (a hash table with `long` keys).
- Number of checks: at most $\lceil \log_2 (\lfloor N / k \rfloor + 1) \rceil \le 17$.
- **Time:** $O(N \log N)$ on average. **Memory:** $O(N)$.
- For comparison, a naive enumeration of lengths and pairs of positions takes $O(N^3)$ and, in the worst case, requires comparing blocks of length up to $N / k$.

## Implementation Notes for Java

- Hashes, powers of the base and keys are stored in `long`. The product of two residues modulo about $10^9$ does not exceed $\approx 10^{18} < 9.2 \cdot 10^{18}$, so it does not overflow `long`. The key $x \cdot M_2 + y$ is also below $\approx 10^{18}$.
- In the formula for $H(i, L)$ the difference may become negative, so the modulus is added before the final remainder is taken.
- For fast input with $N = 2 \cdot 10^5$, use `StreamTokenizer` or `BufferedReader`.