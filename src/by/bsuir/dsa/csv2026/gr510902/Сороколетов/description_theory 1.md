Naive frontier greedy fails (Example 1). The exact $O(N \log N)$ solution uses **DSU** and **`PriorityQueue`** via the tree-contraction theorem (generalized Johnson / Monma–Sidney sequencing).

## 1. Merging blocks
Consecutive blocks $X=(a_1,b_1)$ and $Y=(a_2,b_2)$ require $M \ge a_1$ and $M-a_1+b_1 \ge a_2$, compressing into one block:
$$A_{XY} = a_1 + \max(0, a_2 - b_1), \qquad B_{XY} = b_2 + \max(0, b_1 - a_2).$$
Net balance is preserved ($-A_{XY}+B_{XY} = -a_1+b_1-a_2+b_2$) and merging is associative.

## 2. Unconstrained order
Without dependencies, $X \preceq Y \iff A_{XY} \le A_{YX}$ defines a transitive comparator:
- **Group 0 ($b \ge a$):** before group 1, by $a$ ascending.
- **Group 1 ($b < a$):** after group 0, by $b$ descending.

## 3. Tree contraction
> **Theorem.** The globally minimum non-root block $u$ under $\preceq$ runs **immediately after its parent $p(u)$** in some optimal order.

*Proof:* any block $x \ne p(u)$ directly before $u$ is not an ancestor of $u$ (all ancestors finished earlier), so swapping $x$ and $u$ preserves dependencies without increasing peak RAM ($u \preceq x$). Repeating moves $u$ next to $p(u)$.

**Algorithm:** keep non-root blocks in a min-heap by `(b>=a ? 0 : 1, b>=a ? a : -b)`. Pop best active $u$, find $p = \mathrm{find}(p_u)$ via iterative DSU, merge $u$ into $p$, union $u$ into $p$, and if $p \ne 1$ push updated $p$ (skip stale entries by version). Answer: $A_1$.

**Complexity:** $O(N \log N)$ time, $O(N)$ memory; requires 64-bit `long` and iterative DSU.
