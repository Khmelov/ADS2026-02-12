## A game on a graph

Let $D(v)$ be the minimum guaranteed time from state $v$. For healthy states $D(v) = 0$, for the others

$$
D(u) = \min_{a \text{ from } u} \Big( w_a + \max_{v \in out(a)} D(v) \Big)
$$

The minimum is the move of the orchestrator, the maximum is the move of the environment. The minimum over an empty set equals $\infty$.

## Why simple methods do not work

The graph has cycles, so there is no order for ordinary dynamic programming. The usual Dijkstra algorithm takes the best outcome of an action, while the worst one is needed. Iterating the equation starting from $\infty$ is correct, but in the worst case needs $n$ passes over the whole graph.

## Dijkstra for the game

Finalize states in non-decreasing order of $D$, starting with the healthy ones. For every action keep a counter of outcomes that are not finalized yet. When the counter drops to zero, the state $v$ finalized last gives the maximum, and the action gets the value

$$
w_a + D(v)
$$

This value is used to update the state the action starts from.

**Correctness.** Since $w_a \ge 1$, the value is strictly greater than $D$ of all outcomes of the action. So the state with the smallest value in the queue can no longer be improved: every action that is not ready yet has an outcome with a time that is not smaller.

**Unreachability.** If a state is never finalized, each of its actions has a non-finalized outcome. The environment always picks it and never reaches a healthy state.

History does not help: the strategy "in $u$, run the action that gave $D(u)$" already achieves the value, and the environment does not allow anything better.

## Restoring the first action

Go through the actions from $s$ in increasing order of their numbers and take the first one with $w_a + \max D(v) = D(s)$.

## Complexity

Let $K = \sum k_a$. Every element of the outcome lists is processed once.

* Time: $O(K + (n + m) \log (n + m))$.
* Memory: $O(n + m + K)$.

A finite $D(v)$ does not exceed $(n-1) \cdot 10^9 < 10^{14}$, so the 64-bit type `long` is required.
