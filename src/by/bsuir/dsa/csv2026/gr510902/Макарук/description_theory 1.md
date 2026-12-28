# Theory: binary search on the answer with a greedy check

Trying all splits is impossible: there are exponentially many, and a prefix DP costs $O(n^2 k)$.

**Idea.** Instead of searching for a split, answer the question "can we fit into the limit $L$?". For a fixed $L$ a greedy works: put records into a batch while its cost does not exceed $L$, then start a new batch. This gives the smallest possible number of batches, because every batch takes as many records as it can. The limit is feasible if there are at most $k$ batches and no single record exceeds $L$ by itself. The check takes $O(n)$.

**Monotonicity.** If the limit $L$ is feasible, every $L' > L$ is feasible too. So the smallest feasible $L$ can be found by binary search. Bounds: $H + \max s_i$ from below (at least one record must fit), $H + \sum s_i$ from above (everything in one batch).

**Complexity:** $O(n \log(H + \sum s_i))$ time (about $50$ search iterations), $O(n)$ memory.