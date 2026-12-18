## Brief theory

### Graph model
Grid cells are graph vertices. From each cell there are transitions to 8 neighboring cells: vertically, horizontally, and diagonally. Diagonal movement is always allowed, even if both adjacent orthogonal cells are walls.

The cost of entering a cell depends only on its type:
$$
w(v) = \begin{cases}
5, & \text{if cell } 0, \\
10, & \text{if cell } 1, \\
\infty, & \text{if cell } 2.
\end{cases}
$$

For convenience, movement can be measured in units of 5 feet: a normal cell costs \(1\), difficult terrain costs \(2\), and a wall is impassable. The final answer is multiplied by \(5\).

### Dijkstra's algorithm
Since edge weights are non-negative and may differ from one, Dijkstra's algorithm with a priority queue is used

1. Initialize `dist[start] = 0`, and all other values as `INF`.
2. Push `(0, start)` into the priority queue.
3. Pop the cell with the minimum distance. Iterate over its 8 neighbors:
   - if the neighbor is a wall (`2`), skip it;
   - candidate distance: `dist[cur] + cost(neighbor)`;
   - if it is smaller than `dist[neighbor]`, update the value and push `(new_dist, neighbor)` into the queue.
4. After the search finishes, `dist[target]` is the required cost, or `INF` if no path exists.

### Complexity
- Time: \(O(NM \log(NM))\).
- Memory: \(O(NM)\).

### Unreachable cells
If the target cell is surrounded by walls on all 8 sides, no edge leads into it. Then `dist[target]` remains `INF`, and `-1` is output. Since diagonal steps are allowed even between walls, a cell surrounded by walls only on its 4 orthogonal sides remains reachable.