# Assigning Shifts with Maximum Flow

It seems that the schedule could be built greedily: go through the days and assign the least busy person. But such a solution cannot change its mind, and a poor early choice can make a later day impossible. Flow algorithms can undo earlier decisions, which is exactly what we need.

## Building the Network

Fix a number $L$ and ask: can all shifts be covered so that nobody gets more than $L$? Build a network:

- an edge of capacity $\min(c_i, L)$ from the source to engineer $i$;
- an edge of capacity $1$ from engineer $i$ to day $j$ if $i \in A_j$;
- an edge of capacity $r_j$ from day $j$ to the sink.

![The network for the first example with L = 2](img/network.png)

One unit of flow along the path "source → engineer → day → sink" is one assigned shift. The capacities are exactly the restrictions of the problem.

**Claim.** All shifts can be covered with load at most $L$ if and only if the maximum flow equals $R = \sum r_j$.

**Proof.** A valid schedule gives such a flow directly. Conversely, all capacities are integers, so there is an integral maximum flow. It sends $0$ or $1$ along every engineer–day edge, and the edges carrying $1$ form a schedule. If the flow equals $R$, all edges into the sink are saturated.

The *reverse edges* of the residual network are what undo decisions: by pushing flow back along an edge, the algorithm takes an engineer off a shift and gives it to someone else.

## Binary Search on the Answer

A schedule with load $L$ also works for $L+1$. So the property is monotonic, and the minimum $L$ can be found by binary search on the answer.

Nobody can get more than $D$ shifts, so first we check $L = D$, that is, personal limits only. If the flow $F$ is less than $R$, covering everything is impossible and the answer is `-1 F`. Otherwise we search for $L$ in $[0, D]$:

```java
int l = 0, h = d;
while (l < h) {
    int m = (l + h) / 2;
    if (flow(m) == R) h = m; // nobody gets more than m shifts
    else l = m + 1;
}
```

## Why Shifts Are Sometimes Impossible to Cover

By the max-flow min-cut theorem, the maximum flow equals the minimum cut. If the flow is less than $R$, the cut points to the bottleneck: a group of days that together need more shifts than their available engineers can give within their limits. This generalizes Hall's marriage theorem.

## Complexity

Augmenting paths are found by depth-first search starting from a day that still lacks people (the Ford–Fulkerson method, which here coincides with a generalized Kuhn algorithm). There are at most $K$ successful searches and at most $D$ unsuccessful ones per run, each costing $O(N \cdot D)$. The whole solution takes $O((K + D) \cdot N \cdot D \cdot \log D)$ time and $O(N \cdot D)$ memory.