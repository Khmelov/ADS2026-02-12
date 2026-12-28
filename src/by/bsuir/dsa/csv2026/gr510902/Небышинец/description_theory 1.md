# Finding Connected Components

In the first example, only one pair links a training photo to a test photo, $(1,2)$. Why remove two photos? The chain $1\leftrightarrow 2\leftrightarrow 3$ shows that photos $1$ and $3$ share the same original.

Represent photos as vertices and pairs as edges in an undirected graph. A vertex and all the vertices reachable from it form a **connected component**. The first example has two components, $\{1,2,3\}$ and $\{4\}$.

## Finding one component

Start a depth-first search (DFS) at any unmarked vertex. Mark it and push it onto a stack. While the stack is nonempty, pop the top vertex and examine its neighbors. Mark each unmarked neighbor immediately and push it onto the stack.

Following edges keeps us within one component. Once the stack is empty, no processed vertex has an unmarked neighbor. This means we have explored the entire component.

## Counting photos to remove

During the traversal, count the test photos and record whether we encounter a training photo. It might be the last one we visit, so wait until the stack is empty before deciding.

- If there is a training photo, every test photo in the group is linked to it. Add the test count to the answer.
- Otherwise, the whole group stays in the test set.

As long as unmarked vertices remain, start another traversal from any one of them.

**Complexity.** Each vertex enters the stack once, and each edge is examined from both ends. With adjacency lists, time and space are both $O(n+m)$.