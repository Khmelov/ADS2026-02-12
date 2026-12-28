# Short theory: segment tree with lazy assignment

## Model

The bitmap is a $0/1$ array. For each segment we store a summary of three numbers:

| Field | Meaning |
| :--- | :--- |
| $\mathrm{pre}$ | length of the longest free run touching the left edge |
| $\mathrm{suf}$ | the same for the right edge |
| $\mathrm{best}$ | length of the longest free run inside the segment |

Merging the left node $A$ (length $\ell_A$) and right node $B$ (length $\ell_B$):
$$\mathrm{pre} = \begin{cases}\ell_A + \mathrm{pre}_B,& \mathrm{pre}_A = \ell_A\\ \mathrm{pre}_A,&\text{otherwise}\end{cases},\quad
\mathrm{suf} = \begin{cases}\ell_B + \mathrm{suf}_A,& \mathrm{suf}_B = \ell_B\\ \mathrm{suf}_B,&\text{otherwise}\end{cases},$$
$$\mathrm{best} = \max(\mathrm{best}_A,\ \mathrm{best}_B,\ \mathrm{suf}_A + \mathrm{pre}_B).$$
A run crossing the midpoint is the right tail of the left half plus the left head of the right half; there is no other case, which gives correctness.

## Operations

- **Range assignment** (`2`, and marking busy in `1`): a lazy tag "all free / all busy" makes the update $O(\log N)$; for a node of length $\ell$ the tag "free" gives $(\ell,\ell,\ell)$ and "busy" gives $(0,0,0)$.
- **Find the leftmost run of length $k$** (`1`): if $\mathrm{best}_{\text{root}} < k$ the answer is `-1`. Otherwise descend: if the left child has $\mathrm{best} \ge k$ go left; else if $\mathrm{suf}_L + \mathrm{pre}_R \ge k$ the run crosses the midpoint and starts at $\text{mid} - \mathrm{suf}_L + 1$; else go right. The check order guarantees leftmost. $O(\log N)$.
- **Range query** (`3`): merge the summaries of the covering nodes left to right; the answer is $\mathrm{best}$. Clipping at the boundaries is automatic. $O(\log N)$.

**Total:** $O((N+Q)\log N)$ time, $O(N)$ memory; answers fit into `int`.

## Why nothing simpler works

A `std::set` of free runs cannot answer "longest run in $[l,r]$" with clipping; bit tricks give only a constant-factor $O(N/64)$ per operation ($\approx 6 \cdot 10^{8}$ words per test — borderline). A structure with logarithmic time for all three operations is required.
