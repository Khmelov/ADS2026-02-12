## Algorithm Idea

The solution uses a **segment tree**, a data structure that efficiently processes range queries and individual element updates.

Each node stores the maximum value in its corresponding array segment. Leaf nodes contain individual elements, while internal nodes store the maximum of their children.

## Main Operations

- **Build:** calculate the maximum for each node — `O(N)`.
- **Update:** change the required leaf and recalculate its ancestors — `O(log N)`.
- **Query:** split the requested interval into segments and combine their maximum values — `O(log N)`.

## Correctness and Complexity

The tree invariant is that each node stores the maximum value of its segment. After an update, this property is restored by recalculating the nodes up to the root. A query combines the maximum values of segments covering the requested interval, producing the correct answer.

Total time complexity: `O(N + Q log N)`. Additional space complexity: `O(N)`.