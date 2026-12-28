A naive top-down greedy choice among *currently available* branches fails: a costly parent $(100, 0)$ may hide a lucrative child $(0, 500)$ needed to fund an expensive sibling $(400, 0)$. Sorting by net profit $b_v - a_v$ also fails even without a tree: $(0, 0)$ and $(10, 10)$ both have net profit $0$, yet the second cannot be launched with capital $< 10$.

## The Transaction Semigroup $(A, B)$

Any sequence of executed operations behaves as a single **composite transaction** $(A, B)$: it requires at least $A$ starting capital, and starting with $A$ leaves $B$ at the end (net balance change $B - A$).

If $(A_1, B_1)$ is followed by $(A_2, B_2)$, the balance after the first block is $H - A_1 + B_1$. Passing the second block requires $H - A_1 + B_1 \ge A_2 \iff H \ge A_1 + \max(0, A_2 - B_1)$. Thus, composition $(A_1, B_1) \circ (A_2, B_2) = (A_{\text{new}}, B_{\text{new}})$ obeys the associative law:

$$
\begin{aligned}
A_{\text{new}} &= A_1 + \max(0,\, A_2 - B_1), \\
B_{\text{new}} &= B_2 + \max(0,\, B_1 - A_2).
\end{aligned}
$$

## Johnson's Two-Phase Order (Exchange Argument)

Consider two independent blocks $X = (A_1, B_1)$ and $Y = (A_2, B_2)$. Executing $X$ before $Y$ is at least as good as $Y$ before $X$ iff $A(X \circ Y) \le A(Y \circ X)$ (the net change $B_1 - A_1 + B_2 - A_2$ is order-invariant).

Splitting blocks into **net-gain** ($B \ge A$) and **net-loss** ($B < A$) yields a clean total preorder:
1. Every net-gain block ($B \ge A$) precedes every net-loss block ($B < A$).
2. Among net-gain blocks ($B \ge A$), sort by **ascending $A$** (lowest entry barrier first).
3. Among net-loss blocks ($B < A$), sort by **descending $B$** (largest remaining buffer first).

One can verify directly that this comparator is transitive and defines a valid total preorder.

## Tree Contraction via DSU

Pick the globally **smallest** non-root component $u$ across the *entire* tree under Johnson's order.
- There exists an optimal schedule in which, as soon as $u$'s parent component $p$ finishes, $u$ is executed immediately after $p$: any intermediate block $Z$ placed between $p$ and $u$ cannot strictly precede $u$ in Johnson's order, so swapping $u$ before $Z$ never increases the required capital.
- Therefore, we can **contract** $u$ into $p$: update $(A_p, B_p) \leftarrow (A_p, B_p) \circ (A_u, B_u)$ and union $u$ into $p$ using a Disjoint Set Union (DSU).

Using a lazy-deletion `PriorityQueue` (version array `ver[]`) and iterative DSU path halving, $n - 1$ contractions collapse the entire tree into root $1$, and the answer is $A_1$.

## Complexity

- **Time complexity:** $O(n \log n)$ (at most $2n$ heap insertions across all contractions).
- **Space complexity:** $O(n)$ (all arithmetic uses signed 64-bit `long` additions and `max`, bounded by $2 \cdot 10^{14}$ with zero multiplication or floating-point).