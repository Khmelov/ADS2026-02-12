# Brief Theory: Layer Decomposition and Monotonic Stack

**Layer decomposition.** Write $x_i = \sum_{h \ge 1} b_{i, h}$ with $b_{i, h} = [x_i \ge h] \in \{0, 1\}$. Since $b_{i, h}$ is non-increasing in $h$, all non-zero differences $b_{i, h} - b_{i-1, h}$ at step $i-1 \to i$ share the same sign, so transitions never cancel:

$$
\text{Cost}(x) = \sum_{h=1}^{\infty} \text{Cost}_h(b_{\cdot, h}), \qquad b_{i, h} = 1 \text{ whenever } d_i \ge h.
$$

**Nested layers.** Before the first and after the last $d_i \ge h$, keeping a worker is suboptimal ($b_{0,h}=b_{N+1,h}=0$). A gap $(l, r)$ of length $L = r - l - 1$ is bridged iff $L \cdot C_{\text{run}} < S = C_{\text{up}} + C_{\text{down}}$. As $h$ increases, $L$ over any $k$ only grows, so optimal layers are nested ($b^*_{i, h} \ge b^*_{i, h+1}$).

**Stack invariant and $O(N)$.** Since $d_0 = d_{N+1} = 0$, startups equal shutdowns and $\max(0, d_{N+1}-d_N) = 0$, so the baseline cost of $x_i = d_i$ is:

$$
\text{Baseline} = C_{\text{run}} \sum_{i=1}^{N} d_i + S \sum_{i=1}^{N} \max(0, d_i - d_{i-1}).
$$

The stack stores strictly decreasing left walls of open gaps. When $r$ arrives with $d_r \ge d_{\text{top}}$, lower walls $\text{mid}$ are popped and permanently closed on the right: the new top $l$ spans $\Delta h = \min(d_l, d_r) - d_{\text{mid}}$ layers over length $L = r - l - 1$. If $L \cdot C_{\text{run}} < S$, subtract $\Delta h \cdot (S - L \cdot C_{\text{run}})$.

**Trace on `[4, 1, 1, 4, 2, 5, 1]` ($S=8, C_{\text{run}}=2, \text{Base}=116$):**
- $r=0..2$: `[0,1]` $\to$ pop `1` ($\Delta h=0$), `[0,2]`;
- $r=3$ (`4`): pop `2` ($l=0, \Delta h=3, L=2$, save $12$), pop `0`, `[3]`;
- $r=4,5$: pop `4` ($l=3, \Delta h=2, L=1$, save $12$), pop `3`, `[5]`; $r=6$: `[5,6]`. Total $92$.

**Seeing $x^*$ through layers:** layer $h=1$ spans `[0..6]`, layers $h=2,3,4$ bridge `[1,1]`, layers $h=3,4$ bridge `[2]`, and $h=5$ is active only at $r=5$ — summing to $x^* = [4, 4, 4, 4, 4, 5, 1]$.

**Complexity:** $O(N)$ time, $O(N)$ memory.