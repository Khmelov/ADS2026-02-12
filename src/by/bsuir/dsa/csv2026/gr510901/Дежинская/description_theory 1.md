## Brief Theory

**Idea.** A plain DSU can only merge, but links can also go down. Since the whole log is known, every link has a lifetime interval — the records $[s, e-1]$ during which it is up ($s$ is the `+` record, $e$ is the `-` record, or $e = Q+1$ if the link stays up).

**Model.** Build a segment tree over record numbers $1..Q$. A link's lifetime interval is split into $O(\log Q)$ nodes and the link is stored in the lists of those nodes. For record $t$, the active links are exactly the links in the nodes on the path from the root to leaf $t$.

**Algorithm.** DFS over the tree with a DSU:

1. on entering a node, merge the endpoints of the links in its list and push the merges onto a stack;
2. at leaf $t$, if it is a checkpoint `? v`, answer $\text{size}[\text{find}(v)]$;
3. on leaving the node, undo the merges from the stack.

**Invariant and correctness.** At leaf $t$ the DSU contains exactly the links active at record $t$: each such link lies in exactly one node of its decomposition on the path to $t$, and on leaving a node its links are rolled back, so they do not affect neighboring branches.

**DSU with rollback.** Path compression is incompatible with rollback, so union by size is used: the tree height is at most $\log_2 N$, `find` takes $O(\log N)$, a rollback takes $O(1)$.

**Complexity.** Each link lands in $O(\log Q)$ nodes, each costing $O(\log N)$. Total time is $O((N + Q \log Q)\log N)$, memory is $O(N + Q \log Q)$. A naive graph traversal per checkpoint costs $O(Q \cdot (N+Q))$.