## Key Idea: Binary Search on the Answer

A "minimize the maximum" problem often reduces to an easier question: "can we stay within the value $T$?" Define the predicate

$$\mathrm{ok}(T) = \text{“there is a valid partition with peak load} \le T\text{”}.$$

**Monotonicity.** If $\mathrm{ok}(T)$ is true, then $\mathrm{ok}(T+1)$ is true as well: the same partition still works. Hence the answer is the smallest $T$ for which $\mathrm{ok}(T)$ holds, and it can be found by binary search on the segment $[L, R]$, where

- $L = \max_i a_i$: every record lies in some segment, so the peak is at least the largest record;
- $R = \sum_i a_i \le 2 \cdot 10^{14}$: if $\mathrm{ok}$ is true for any value at all, it is true for $T = R$.

## Greedy Check of $\mathrm{ok}(T)$ in $O(N)$

Scan the records from left to right while maintaining the current segment (its sum and its length). Append the next record to the current segment if afterwards the sum is $\le T$ and the length is $\le M$; otherwise close the segment and start a new one with this record. If some record has $a_i > T$, the answer is "no". If the scan produces $c$ segments, then $\mathrm{ok}(T)$ is true $\Leftrightarrow$ $c \le K$.

**Why the greedy is correct.** Fix $T$. The valid segments starting at position $l$ are closed under taking prefixes: if $[l, r]$ is valid (sum $\le T$, length $\le M$), then $[l, r']$ is valid for every $l \le r' < r$. Suppose the greedy takes $[1, g_1]$ as its first segment and some valid partition takes $[1, r_1]$; by the definition of the greedy, $g_1 \ge r_1$. In that partition, replace the first segment by $[1, g_1]$ and trim the overlapping part off the following segments (the remaining suffix of a valid segment is still valid; segments that become empty are dropped). The number of segments does not increase. By induction on the number of segments, the greedy produces the minimum possible number of segments for the given $T$.

## Existence of a Solution

For $T = R = \sum a_i$ the sum limit has no effect, only the limit $M$ remains, and the greedy produces exactly $\lceil N / M \rceil$ segments. Hence a solution exists if and only if $\lceil N / M \rceil \le K$; in code it is simpler and safer to test this by calling $\mathrm{ok}(R)$ than by computing $K \cdot M$. If $\mathrm{ok}(R)$ is false, print $-1$.

## Complexity

- Time: $O(N \log \sum a_i)$. Binary search over a range of length up to $2 \cdot 10^{14}$ takes about $48$ iterations, each costing $O(N)$, which is on the order of $10^7$ operations for $N = 2 \cdot 10^5$.
- Memory: $O(N)$ to store $a_i$ ($O(1)$ extra).
- For comparison: a linear scan of $T$ from $L$ to $R$ costs $O(N \cdot \sum a_i)$, and the DP $dp[j][i]$ — the minimum peak for splitting the first $i$ records into $j$ segments — needs $O(K N^2)$ (or $O(K N M)$ when the length limit is used) and also exceeds the time limit.

## Common Mistakes

- Storing sums in a 32-bit type: $\sum a_i$ reaches $2 \cdot 10^{14}$.
- Computing $K \cdot M$ to test whether a solution exists: the product reaches $10^{18}$; checking $\mathrm{ok}(R)$ is safer.
- Forgetting the lower bound $L = \max a_i$ and accepting a $T$ for which some record does not fit even into an empty segment.
- Starting the binary search without checking that a solution exists: it would return $R$ instead of $-1$.
