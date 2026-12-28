# Brief Theory: Graph Traversals and Hashing

This problem requires finding the maximum consistent subset of testimonies. It is a classic problem on analyzing **functional graphs** with edge filtering based on string hashes.

### 1. Graph Modeling
Each interviewed person represents a vertex. The testimony "I received it from \(P_i\)" creates a directed edge from \(P_i\) to \(ID\). 
Since each person names exactly one source, the out-degree of every vertex is 1. Such a graph is called a **functional graph**. It consists of a set of trees whose roots eventually lead into cycles.

### 2. The Role of Hashing
The hash acts as a digital signature. An edge \((P_i \to i)\) is considered valid if and only if the presented hash belongs to Vadim's set of hashes and matches the true hash of \(P_i\). 
*Note:* If we were generating hashes randomly on the fly, we would have to account for the birthday paradox. The probability of a collision when generating \(n\) random values is estimated as \(\approx \frac{n^2}{2d}\) (where \(d\) is the hash space size). Therefore, in this problem, the hashes are given explicitly and guaranteed to be distinguishable.

### 3. Algorithm
We need to find the largest possible tree growing from the root \(0\) (Vadim) using only valid edges.
1. **Validation:** Discard vertices whose hashes do not match the source's hash.
2. **Depth-First Search (DFS):** Run a traversal starting from vertex \(0\). Visit only those vertices reachable via valid edges.
3. **Counting Liars:** All vertices not visited during the traversal (those stuck in isolated cycles or pointing to invalid nodes) are declared liars.

The overall time complexity of the algorithm is:
\[
\mathcal{O}(N + K)
\]
where \(K\) is the number of interviewed people, and the space complexity is \(\mathcal{O}(N)\).