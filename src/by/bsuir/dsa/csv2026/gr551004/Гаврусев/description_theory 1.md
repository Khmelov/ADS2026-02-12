# Telemetry Batch Flushing

Let $S[b] = \sum_{i=1}^{b} a_i$, $\mathrm{dp}[b]$ = min cost for first $b$ records,
$\mathrm{dp}[0]=0$. The last frame covers $[p+1, b]$, hence

$$\mathrm{dp}[b] = \min_{p}\ \big(\mathrm{dp}[p] + c + \tfrac{(b-p)(b-p+1)}{2}\big),$$

where $p$ is admissible: $b-M \le p \le b-1$ and $S[b] - S[p] \le K$.

$\mathrm{lo}[b] = \min\{p : S[b]-S[p] \le K\}$ is non-decreasing. Admissible $p$:
$[\max(\mathrm{lo}[b],\, b-M),\, b-1]$. If $\max a_i > K$, answer $-1$; otherwise
one-record frames are always admissible.

**Correctness.** Any split of first $b$ records ends with $[p+1, b]$ for admissible
$p$; by induction the prefix costs $\ge \mathrm{dp}[p]$. The minimum over $p$
attains the optimum.

**Optimisation.** $w(p,b) = c + \frac{(b-p)(b-p+1)}{2}$. For $t < j$, $w(j,b) -
w(t,b)$ strictly decreases in $b$ (one crossing) $\Rightarrow$ $\mathrm{argmin}_p$
is non-decreasing. Keep candidates in a queue; each covers its own interval of $b$.

$R[p] = \min(p+M,\ \max\{b : \mathrm{lo}[b] \le p\})$ — last index where $p$ is
admissible. $R[p]$ is non-decreasing.

**Key subtlety.** The textbook monotone queue fails: a candidate $t$ that loses to
a newer $j$ on their entire overlap must NOT be discarded when $j$ leaves the
window earlier (that is exactly when $t$ is needed again). Insertion rule:
* if $j$ is no worse than the back $t$ from their first common point — drop $t$;
* otherwise keep $t$, shorten its interval; $j$ starts at
  $\min(R[t]+1,\, \text{crossing point})$.

Advance the queue head when it falls below $\max(\mathrm{lo}[b], b-M)$ or
$R[\text{head}] < b$. Every candidate is inserted and removed once; one binary
search per insertion. Total: $O(N \log N)$ time, $O(N)$ memory.

Diagram: `img/telemetry_batching.png`.
