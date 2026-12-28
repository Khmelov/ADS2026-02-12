## Brief theory

Use a segment tree. Each node stores the lengths of its longest alternating prefix and suffix without `X`, along with the length and start of its best alternating segment. A leaf containing `A` or `B` has length one for all three values. A leaf containing `X` has zero for all three lengths.

When merging two nodes, the best segment lies entirely in one child or crosses the boundary between them. Crossing is possible when both characters at the boundary are available and differ. In that case, the longest crossing segment joins the entire alternating suffix of the left child to the entire alternating prefix of the right child. Choose the longest candidate and break ties by its earlier start.

The parent's prefix can extend into the right child when the prefix covers the whole left child and the boundary can be crossed. Its suffix extends to the left under the symmetric condition. After each update, recompute the path from the changed leaf to the root. The root describes the whole forecast. Print `0 0` if its best length is less than two.

Building the tree takes $O(n)$ time. Each update takes $O(\log n)$, and reading the answer from the root takes $O(1)$. The tree uses $O(n)$ additional space.
