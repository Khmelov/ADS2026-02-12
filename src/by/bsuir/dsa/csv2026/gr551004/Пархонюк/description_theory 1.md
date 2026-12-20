## Model

Let $P_i = s_1 + \ldots + s_i$, and let $dp_i$ be the minimum cost of sending the first $i$ events, $dp_0 = 0$. Try every possible start of the last request:

$$dp_i = \min_{j \in [l_i,\, i-1]} \left( dp_j + \left\lceil \frac{H + P_i - P_j}{U} \right\rceil \right).$$

Here $l_i$ is the smallest index $j$ such that $i - j \le K$ and $H + P_i - P_j \le B$. Sizes are positive, so $l_i$ never decreases and is maintained with two pointers. Direct enumeration costs $O(nK)$, which is $O(n^2)$ in the worst case.

## Separating the variables

The ceiling prevents separating $i$ from $j$. Write $P_j = a_j U + b_j$ and $H + P_i + U - 1 = QU + R$ with $0 \le b_j, R < U$. Then

$$\left\lceil \frac{H + P_i - P_j}{U} \right\rceil = Q - a_j - [\,b_j > R\,],$$

where $[\cdot]$ equals $1$ if the condition holds and $0$ otherwise. Therefore

$$dp_i = Q + \min_j \left( v_j - [\,b_j > R\,] \right), \qquad v_j = dp_j - a_j.$$

## Key observation

Let $m$ be the minimum $v_j$ in the window. Candidates with $v_j \ge m + 1$ give at least $Q + m$, so they are no better than any candidate with $v_j = m$. Hence it is enough to take, among the candidates with $v_j = m$, the one with the **largest** $b_j$.

So we need a sliding window minimum over the pairs $(v_j, -b_j)$ in lexicographic order. The order of the pairs does not depend on $i$, so a standard monotonic queue works.

## Queue invariant

Keys in the queue strictly increase from front to back. Before adding index $j$, remove from the back all elements whose key is not smaller than the new one: they are no better and will leave the window earlier. Remove indices smaller than $l_i$ from the front. The front element is the optimal candidate.

## Complexity

Each index is added and removed at most once, and the pointer $l_i$ only moves forward. Time is $O(n)$, memory is $O(n)$. All sums are stored in 64-bit integers.