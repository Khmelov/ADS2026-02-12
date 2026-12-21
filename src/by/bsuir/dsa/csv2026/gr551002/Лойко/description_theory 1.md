### Core Model
To perform fast prefix lookups, we use a Prefix Tree (Trie)**—a rooted tree where each edge is labeled with an alphabet character, and each node corresponds to a specific prefix of the dictionary strings.

To avoid traversing the entire subtree of a matched node on every query (which would degrade back to $O(N)$ per query in the worst case), we **precompute the optimal answer inside each node.

### Invariant and Construction
1. Sort the pairs $(s_i, w_i)$ by priority: first in descending order of popularity $w_i$, and in ascending lexicographical order of $s_i$ to break ties. Assign each string its rank $r \in \{0, 1, \dots, N - 1\}$ in this sorted order.
2. Insert the sorted strings into the Trie one by one. In each node $v$, store a single integer bestIdx representing the index of the highest-priority string passing through $v$ (initialized to -1).
3. Invariant: When inserting a string with rank $r$, if a visited node $v$ has v.bestIdx == -1, set v.bestIdx = r; otherwise, leave it unchanged. Because strings are inserted in strictly decreasing order of priority, the first string to reach node $v$ is guaranteed to be the optimal answer for the entire subtree rooted at $v$.

### Query Processing
For a prefix $p_j$, traverse down from the root following characters $p_j[0], p_j[1], \dots, p_j[|p_j|-1]$:
* If a required transition does not exist at any step, output -1.
* Otherwise, reach node $v$ corresponding to $p_j$ and return the string at v.bestIdx in $O(1)$ time.

### Complexity Analysis
Let $S = \sum_{i=1}^{N} |s_i|$, $P = \sum_{j=1}^{Q} |p_j|$, and alphabet size $|\Sigma| = 27$ (a`–`z and _).
* Time Complexity:
  * Sorting the dictionary: $O(S \log N)$ accounting for string comparisons.
  * Building the Trie: $O(S)$.
  * Answering all queries: $O(P)$.
  * Overall time complexity: $O(S \log N + P)$, well within the 1.5-second limit.
* Space Complexity: The number of Trie nodes is at most $S + 1 \le 5 \cdot 10^5 + 1$. Storing transitions in a flat integer array of size $27 \cdot (S + 1)$ takes roughly $54\text{ MB}$, fitting comfortably within the $256\text{ MB}$ limit while avoiding object allocation and GC overhead in Java.

*(Note: An alternative approach sorts the dictionary lexicographically, finds the prefix range boundaries via two binary searches, and answers range-maximum queries using a Sparse Table in $O(S \log N + P \log N)$ time.)*