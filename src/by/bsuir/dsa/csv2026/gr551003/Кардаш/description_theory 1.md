If the balance of a wallet only changed at the end of the ledger, answering "when will it first go negative" would be easy: compute prefix sums and use binary search. The catch is that the ledger is not static: a correction of one operation shifts all subsequent prefix sums, and recomputing them is $O(N)$ per correction. Scanning the range naively for every request is $O(N)$ as well. With $N, Q = 2 \cdot 10^5$ both approaches give about $4 \cdot 10^{10}$ steps.

We need a structure that can both change an element and find "the first moment the sum drops below a threshold" in $O(\log N)$. It can be built on top of a segment tree.

## What to store in a node

For a segment of operations $a_l, \dots, a_r$ two numbers are stored:

* $\mathrm{sum}$ — the sum of all elements of the segment;
* $\mathrm{mn}$ — the minimum over **non-empty** prefix sums of the segment, i.e. $\min_{l \le k \le r} \sum_{j=l}^{k} a_j$.

For a leaf, $\mathrm{sum} = \mathrm{mn} = a_i$.

If a segment consists of a left part $L$ and a right part $R$, then a prefix either lies entirely inside $L$, or covers all of $L$ and a part of $R$. Hence

$$
\begin{aligned}
    \mathrm{sum}_{LR} & = \mathrm{sum}_L + \mathrm{sum}_R, \\
    \mathrm{mn}_{LR} & = \min\bigl(\mathrm{mn}_L,\ \mathrm{sum}_L + \mathrm{mn}_R\bigr).
\end{aligned}
$$

The tree is built in $O(N)$. A correction `1 i x` replaces a leaf and recomputes these formulas on the path to the root, which is $O(\log N)$.

## A request: descending the tree

A request `2 l r b` asks for the first $k \in [l, r]$ such that $b + \sum_{j=l}^{k} a_j < 0$. The range $[l, r]$ is split into $O(\log N)$ tree nodes, which are visited left to right. Let $acc$ be the sum of all nodes already visited (initially $acc = 0$). Then

> The balance goes negative inside a node if and only if $acc + \mathrm{mn} < -b$.

If the condition fails, there is no negative balance inside the node, so we add its $\mathrm{sum}$ to $acc$ and move on to the next node. If it holds, the answer lies inside this node and we descend into it: go to the left child; if the condition fails there, add its $\mathrm{sum}$ and search the right child. When a leaf is reached, return its index. If all $O(\log N)$ nodes were visited and the condition never held, the answer is $-1$.

**Proof of correctness.** Before a node starting at position $s$ is processed, the variable $acc$ equals $\sum_{j=l}^{s-1} a_j$. The balance after operation $k$ inside the node is $b + acc + \sum_{j=s}^{k} a_j$, and its minimum over the node is $b + acc + \mathrm{mn}$. Therefore the condition $acc + \mathrm{mn} < -b$ is equivalent to the node containing some $k$ with a negative balance. Since nodes are visited left to right, and inside a node the left child is checked before the right one, the **smallest** such $k$ is found.

The descent follows a single branch: after the condition first holds, in every node we pick one of two children and never come back, so a request takes $O(\log N)$.

## Complexity

* Time: $O(N + Q \log N)$.
* Memory: $O(N)$ — two 64-bit values per node.

*Note*: the values $a_i$ and $b$ reach $10^9$ and $10^{15}$, and their sums are of order $10^{15}$, so $\mathrm{sum}$, $\mathrm{mn}$ and $acc$ must all be stored in a 64-bit type. A balance of exactly zero is not an overdraft: the condition must be strict ($<$).
