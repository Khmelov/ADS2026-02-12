**Model.** Build a segment-trie over all templates. Each node holds:
- `lit`: hash map literal-segment → node;
- `par`: a single parameter child (all `{name}` at a given position merge into one node);
- `wc`: a single wildcard child (always a leaf);
- `term` + `best`: terminal flag and the lexicographically smallest original template reaching this node.

**Invariant.** When walking the trie from the root along a query, the node depth equals the index of the current query segment. Hence memoization may key on `node` alone.

**Algorithm.** For every query run a DFS with branch order `literal → param → wildcard`. The first successful completion is the correct answer, because DFS order coincides with the left-to-right priority vector; on failure of a preferred branch, backtrack and try the next. A per-query generation stamp prevents revisiting the same trie node.

**Correctness.** DFS order corresponds to the left-to-right priority rule (literal < parameter < wildcard); lexicographic tie-breaking is realised by storing the smallest original template in the terminal node.

**Complexity.** $V$ trie nodes, $L$ total query segments. Worst case $O(V)$ per query; typical expected time $O(V + L)$ because DFS terminates as soon as a match is found. Memory $O(V + \text{total template length})$.