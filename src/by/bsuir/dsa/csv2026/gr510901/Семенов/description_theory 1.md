Selecting prerequisites

Store each edge $u\to v$ in the successor list of $u$ and the predecessor list of $v$. Traverse the reverse edges from $T$ using a queue and a visited array. This marks exactly the vertices that can reach the target, including the target itself. Every predecessor of a marked vertex is also marked.

## Completion time

Let $F(v)$ denote the earliest completion time of module $v$. For a vertex with no predecessors, $F(v)=d_v$. Otherwise,

$$F(v)=d_v+\max_{u\to v}F(u).$$

The module must wait for the last prerequisite to finish. With enough workers it can start immediately afterwards. Thus the formula gives both a lower bound and an achievable completion time.

## Evaluation order and correctness

Run Kahn's algorithm on the marked vertices. For each vertex, maintain the number of unprocessed incoming edges and the maximum finish time among processed predecessors, initially $0$. Enqueue all marked vertices with a zero count.

When removing $u$ from the queue, add $d_u$ to the accumulated maximum. For each edge to a required vertex $v$, update its maximum with $F(u)$ and decrement its count by one. Duplicate edges are counted and decremented equally often and do not change the maximum.

When the count reaches zero, all prerequisites have been considered. Induction over the removal order proves that each computed finish time is minimal. If the queue empties before $T$ is removed, each remaining vertex has a remaining predecessor. Following these predecessors must eventually reveal a cycle. It blocks the target, so the answer is $-1$.

The two traversals take $O(N+M)$ time and $O(N+M)$ space. A queue avoids stack overflow on long chains. Store times in `long`.