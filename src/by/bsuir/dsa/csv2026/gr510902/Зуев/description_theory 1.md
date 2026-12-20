Running plain shortest paths on the $N$-server graph fails because the best continuation from server $v$ depends on the file's current state (e.g., arriving compressed at a relay before a security-check link leads to a dead end).

## Two-Layer State-Space Graph

Model each state as $(v, s)$, where $v \in \{1, \dots, N\}$ is the server and $s \in \{0, 1\}$ is the mode ($0$ raw, $1$ compressed). Build $G' = (V', E')$:
- **Vertices:** $|V'| = 2N$; encoded as $(v, 0) \mapsto 2(v-1)$ and $(v, 1) \mapsto 2(v-1)+1$.
- **Mode switch on server $v$:** if $c_v \ge 0$, add $(v, 0) \xrightarrow{c_v} (v, 1)$; if $d_v \ge 0$, add $(v, 1) \xrightarrow{d_v} (v, 0)$.
- **Link $u_j \to v_j$:** if $r_j \ge 0$, add $(u_j, 0) \xrightarrow{r_j} (v_j, 0)$; if $z_j \ge 0$, add $(u_j, 1) \xrightarrow{z_j} (v_j, 1)$.

In total $|E'| \le 2N + 2M$. The problem reduces directly to the shortest path from $(1, 0)$ to $(N, 0)$ in $G'$, naturally handling cycles, parallel links, repeated mode switches, and detour decompression from $N$.

## Dijkstra's Algorithm and Correctness

All edge weights are non-negative ($w \ge 0$), so **Dijkstra's algorithm with a binary min-heap** applies. Maintain $\text{dist}[x]$ ($\text{dist}[(1,0)] = 0$, $+\infty$ elsewhere) and a min-heap of pairs $(d, x)$. Pop the minimum $(d, x)$: if $d > \text{dist}[x]$, skip the stale entry; otherwise relax each edge $(x \to y, w)$: if $d + w < \text{dist}[y]$, update $\text{dist}[y]$ and push $(d + w, y)$.

**Invariant:** On the first valid pop of $x$, $\text{dist}[x] = \delta((1,0), x)$.

*Proof sketch.* Suppose $x$ is the first state popped with $\text{dist}[x] > \delta(x)$, and let $(a \to b)$ be the first edge on a shortest path to $x$ crossing from a settled state $a$ to an unsettled state $b$. Relaxing from $a$ ensured $\text{dist}[b] \le \delta(a) + w(a,b) = \delta(b)$. Since $w \ge 0$, $\delta(b) \le \delta(x)$, giving $\text{dist}[b] \le \delta(x) < \text{dist}[x]$ — contradicting that $x$ had the minimum key. We may terminate once $(N, 0)$ is popped.

## Complexity and Common Pitfalls

- **Time:** Heap size is bounded by $O(|E'|) = O(N + M)$. With parallel links allowed (multigraph, e.g. $N=2, M=2\cdot 10^5$):
  $$O\big((|V'| + |E'|) \log |E'|\big) = O\big((N + M) \log(N + M)\big).$$
  *(Simplifies to $O((N + M) \log N)$ if parallel edges are deduplicated or in simple graphs.)*
- **Space:** $O(N + M)$.
- **Pitfalls:** 32-bit `int` overflows (use 64-bit `long` and large `INF`); `0` ms is valid while `-1` means forbidden; relax with strict `<` (avoids infinite loops on zero-weight cycles); always check `if (curDist > dist[node]) continue;`.