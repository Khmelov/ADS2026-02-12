### Idea
The goal is to make an array non-decreasing with the minimum total cost of $\pm 1$ operations. The cost function for modifying each element is piecewise linear and convex; furthermore, the prefix-minimum operation preserves convexity while effectively "truncating" the right branch of the function.

### Approach
* **DP Formulation:** $\text{dp}[i][x] = \text{cost}_i(x) + \min_{y \le x} \text{dp}[i-1][y]$.
* **Slope Trick / Heap:** Maintain the "slope change points" (kinks) in a max-heap. When the current optimum exceeds a new value, add the transition cost accordingly.
* **Overflow and Portability:** Use a 64-bit integer type (`long`) for the total cost and rely on standard data structures that are not specific to any particular programming language.

### Complexity
* **Time Complexity:** $O(n \log n)$ when using a heap (or $O(n \cdot V)$ for a small range of values ​​in a basic DP approach).
* **Space Complexity:** $O(n)$ to store the elements in the heap.