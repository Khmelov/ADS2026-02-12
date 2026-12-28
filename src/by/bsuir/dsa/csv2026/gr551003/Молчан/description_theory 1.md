# Theory: Channel Bandwidth

## Model

Let $c = v \cdot T$ be the capacity of one window. Denote by $f(v)$ the minimum number of windows sufficient to transfer all segments in order at speed $v$ (if some segment is larger than $c$, then $f(v) = \infty$). We need the minimum $v \in [1, V]$ such that $f(v) \le K$.

**Invariant (monotonicity).** The function $f(v)$ does not increase as $v$ grows: any split that is valid for capacity $c$ is also valid for a larger capacity. Hence the set of suitable speeds is a ray $[v^*, V]$, and $v^*$ can be found by binary search on the answer.

## Checking a speed with a greedy algorithm

To compute $f(v)$ we scan the segments and fill the current window while the next segment fits. If it does not fit, we open a new window. If a segment is larger than $c$, the speed is not suitable.

**Correctness (exchange argument).** Take an optimal split. If its first group is not maximal, move its right border to the right as far as possible: the groups to the right lose a few first segments, so their sums only decrease and the number of windows does not grow. Repeating this for the next groups shows that the greedy split uses no more windows than any other.

## Binary search

1. Check speed $V$. If $f(V) > K$, the answer is $-1$.
2. Otherwise find on $[1, V]$ the smallest $v$ with $f(v) \le K$: if $f(\text{mid}) \le K$, move the right border, otherwise the left one.

## Complexity

- Time: $O(N \log V)$. One check takes $O(N)$, binary search makes about $\log_2 10^{14} \approx 47$ steps, about $10^7$ operations in total. Trying all speeds in order takes $O(NV)$ and does not fit the limit.
- Memory: $O(N)$ for the array of sizes (or $O(1)$ if the input is read as a stream).

## Overflow

The total size reaches $2 \cdot 10^{14}$ and $v \cdot T \le 10^{14} \cdot 10^4 = 10^{18}$, which fits a 64-bit `long` ($\approx 9.2 \cdot 10^{18}$) but not int32. The speed, the window capacity and the accumulated sum are stored in `long`.
