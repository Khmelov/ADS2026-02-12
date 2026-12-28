Searching for each pattern separately costs $O(|T| \cdot K)$, and there can be about $|T| \cdot K$ occurrences, so enumerating them is out of the question. We need a single pass over the text: the Aho-Corasick automaton.

## The Automaton

Build a *trie* of the patterns: a rooted tree whose edges are labeled with letters. The path from the root to a vertex spells a string, and common prefixes of the patterns are stored once. We identify a vertex with this string $v$, its depth is $\mathrm{depth}[v] = |v|$; a vertex is *terminal* if $v$ is one of the patterns. Let $S = \sum |P_i|$.

**Definition.** The *suffix link* $\mathrm{link}[v]$ is the longest proper suffix of $v$ present in the trie. The *transition* $\delta(v, c)$ is the longest suffix of $v + c$ present in the trie.

They are computed by a breadth-first traversal in order of depth:

$$
\mathrm{link}[u] = \delta(\mathrm{link}[v], c) \;\text{ for an edge } v \xrightarrow{c} u, \qquad \delta(v, c) = \delta(\mathrm{link}[v], c) \;\text{ if there is no edge.}
$$

After reading $T[1..i]$, the automaton is in the vertex $v_i$, the longest suffix of $T[1..i]$ present in the trie. The patterns ending at $i$ are the terminal vertices on the chain $v_i \to \mathrm{link}[v_i] \to \dots$ Walking it is slow, so in BFS order we compute the length of the longest one:

$$
\mathrm{longest}[v] = \begin{cases} \mathrm{depth}[v], & v \text{ is terminal}, \\ \mathrm{longest}[\mathrm{link}[v]], & \text{otherwise.} \end{cases}
$$

## The Answer

**$M$.** Put $s_i = i - \mathrm{longest}[v_i] + 1$ (or $+\infty$ if $\mathrm{longest}[v_i] = 0$) and $m[p] = \min_{i \ge p} s_i$.

**Claim.** Position $p$ is masked $\iff m[p] \le p$.

If $m[p] = s_i \le p \le i$, then $p \in [s_i, i]$. Conversely, if $p \in [l, r]$ is an occurrence, then $s_r \le l \le p$ and $r \ge p$. The values $m[p]$ are computed by a right-to-left pass. One cannot grow the union left to right: the intervals are ordered by their right end, and a late interval can cover a "hole" between earlier ones.

**$R$.** Mark the vertices the automaton visited, and in order of decreasing depth push the mark along the link: if $v$ is marked, mark $\mathrm{link}[v]$. Then $R$ is the number of marked terminal vertices.

## Complexity

$O(S \cdot |\Sigma| + |T|)$ time and memory; for $|\Sigma| = 26$ the transition table takes about $52$ MB. The answers do not exceed $10^6$, so `int` is enough.