## Binary Search Trees and Dynamic Sets

In this problem we maintain a dynamic set of tasks keyed by $(\text{priority}, \text{id})$ and need to answer two kinds of queries fast: the maximum key and the sum of weights over all keys with priority at least a threshold. Both operations must run in $O(\log N)$ for $Q \le 2 \cdot 10^5$.

### Balanced Binary Search Tree

**Definition.** A *binary search tree* (BST) is a binary tree where each node stores a key, and for every node $v$ all keys in its left subtree are smaller than the key of $v$, while all keys in its right subtree are larger.

If the tree is unbalanced, its height may reach $N$ and all operations degrade to $O(N)$. Therefore, in practice one uses *balanced* binary search trees — red-black, AVL, or a treap — which restore height $O(\log N)$ after every insertion and deletion using rotations or split/merge.

In our problem the key is the pair

$$
\text{key} = (p, -\text{id}),
$$

compared lexicographically. Then:

- the maximum priority corresponds to the maximum key;
- for equal priorities, the task with the smaller $\text{id}$ is more urgent, i.e. the one with the larger $-\text{id}$.

### Subtree Aggregate

To answer `SUM P`, each node additionally stores

$$
\text{subtree\_sum}(v) = w(v) + \text{subtree\_sum}(\text{left}(v)) + \text{subtree\_sum}(\text{right}(v)).
$$

It is recomputed in $O(1)$ after a node changes and updated along the path from the changed node to the root. For fast access to a node by $\text{id}$ (needed for `DEL` and `UPD`), we also keep a dictionary $\text{id} \to \text{node}$.

### Operations

- `ADD id p w` — insert a new node with key $(p, -\text{id})$ and weight $w$; update $\text{subtree\_sum}$ along the path. Time $O(\log N)$.
- `DEL id` — find the node via the dictionary and delete it from the tree with rebalancing. Time $O(\log N)$.
- `UPD id p` — delete the node with the old key and insert it with the new one; the weight is preserved. Time $O(\log N)$.
- `TOP` — maximum key: descend right to the end. Time $O(\log N)$.
- `SUM P` — descend the tree accumulating sums of right subtrees. Time $O(\log N)$.

### The `SUM P` Query

The idea is to walk down from the root. If the current node has priority $p \ge P$, then **its entire right subtree** has keys larger than the current one and therefore also satisfies the condition — add $\text{subtree\_sum}(\text{right})$ and the node's own weight to the answer and continue into the left subtree (there may be more matching nodes). If $p < P$, then the whole left subtree does not match either — go right.

$$
\text{SUM}(P): \quad
\begin{cases}
\text{res} \mathrel{+}= w(v) + \text{subtree\_sum}(\text{right}(v)), & v \to \text{left}(v), \text{ if } p_v \ge P,\\
v \to \text{right}(v), & \text{otherwise.}
\end{cases}
$$

### Correctness

The BST invariant on the key $(p, -\text{id})$ guarantees that the maximum is at the rightmost node, and that all keys with $p \ge P$ form a suffix of the sorted order. The $\text{subtree\_sum}$ invariant guarantees that adding the right-subtree sum accounts exactly for the nodes not yet counted that certainly satisfy the condition. Induction on the tree height yields correctness of both operations.

### Complexity

All operations — `ADD`, `DEL`, `UPD`, `TOP`, `SUM` — run in $O(\log N)$ for a balanced tree. Memory is $O(N)$ for nodes and the dictionary. Total: $O(Q \log Q)$ time and $O(Q)$ memory.