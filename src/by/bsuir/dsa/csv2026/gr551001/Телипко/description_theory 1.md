# Top Most Frequent on a Range

The sum and the minimum on a range are assembled from the answers on its parts, which is why a segment tree works for them. The most frequent values do not add up like that, and here square root decomposition helps.

**Problem.** Records arrive one by one: a moment $t$ (non-decreasing), a value $s$ and a weight $d$. For a query, find the $k$ values with the most records such that $a \le t \le b$; on a tie the one with the larger sum of weights ranks higher, then the one with the smaller value.

The moments do not decrease, so the records of the period occupy a range of indices $[l, r]$, whose ends are found by binary search. From now on we work with an array that is only appended to.

## Why not a segment tree

Let $k = 1$, on the left $A$ occurs $5$ times and $C$ occurs $4$, on the right $B$ occurs $5$ times and $C$ occurs $4$. The halves remember only $A$ and $B$, while on the whole range $C$ wins with eight occurrences. To lose nothing, a node would have to store the counters of all values.

## Square root decomposition

Split the array into blocks of $c$ elements and for every pair of blocks $(i, j)$ compute the top on the whole blocks from the $i$-th to the $j$-th. A query is a middle of whole blocks, whose answer is ready, and two edges shorter than $c$.

The key of a value is the pair (number of records, sum of weights). If records are added to a range, the key of no value decreases. Therefore every value of the answer either occurs on the edges or belongs to the top of the middle.

Indeed, let $x$ from the answer not occur on the edges. Then its key on the whole range is the same as on the middle. Any $y$ that beats $x$ on the middle beats it on the whole range as well. There are fewer than $k$ such $y$, otherwise $x$ would not be in the answer, so $x$ is in the top of the middle.

In total there are at most $k + 2c$ candidates. The key of each is computed from the sorted list of positions of its records and prefix sums of weights: two binary searches.

**Invariant.** After block $j$ is closed, for every $i \le j$ the table holds the exact top $k$ of blocks $i..j$ with the keys. A block that is not full is not in the table and counts as the right edge, so nothing has to be rebuilt when records are added.

When block $j$ fills up, by the same argument the top for $(i, j)$ is sought among the top for $(i, j - 1)$ and the values of block $j$. Go over $i$ from $j$ downwards and accumulate counters only for the values of block $j$.

## Complexity

Precomputation costs $O\left(\frac{n^2 k}{c}\right)$, and $q$ queries cost $O(q c (\log n + k))$. Equating the terms gives

$$
c = n \sqrt{\frac{k}{q (\log n + k)}}, \qquad O\left(n \sqrt{q k (\log n + k)}\right).
$$

For $n = 2 \cdot 10^5$, $q = 10^5$, $k = 5$ this is $c \approx 300$, in practice $c = 256$. Memory is $O\left(n + S + \left(\frac{n}{c}\right)^2 k\right)$, where $S$ is the number of distinct values; the table takes about $24$ MB.

If all queries are known in advance, Mo's algorithm with rollback of the left border also works in $O(n \sqrt q \cdot k)$. The table is needed when an answer is required at once.
