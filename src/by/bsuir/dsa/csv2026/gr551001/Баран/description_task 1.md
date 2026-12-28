# Brief Theory: Binary Search Trees and Dynamic Sets

## Problem and Idea

We need to maintain a dynamic set of tasks keyed by $(\text{priority}, \text{id})$ and support two operations fast: finding the maximum key and computing the total weight of all tasks with priority at least a threshold. For $Q \le 2 \cdot 10^5$, both operations must run in $O(\log N)$.

A naive array takes $O(N)$ per query, so a **balanced binary search tree** (red-black, AVL, or a treap) is used.

## Key and BST Invariant

The key of a node is the pair

$$
\text{key} = (p, -\text{id}),
$$

compared lexicographically. Then:

- the maximum priority corresponds to the maximum key;
- for equal priorities, the task with the smaller $\text{id}$ is more urgent, i.e. the one with the larger $-\text{id}$.

**BST invariant:** for every node $v$, all keys in its left subtree are smaller than the key of $v$, and all keys in its right subtree are larger.

## Subtree Aggregate

Each node stores the sum of weights in its subtree:

$$
\text{subtree\_sum}(v) = w(v) + \text{subtree\_sum}(\text{left}(v)) + \text{subtree\_sum}(\text{right}(v)).
$$

It is recomputed in $O(1)$ and updated along the path from the changed node to the root. For fast access by $\text{id}$ (operations `DEL` and `UPD`), a dictionary $\text{id} \to \text{node}$ is additionally maintained.

## Operations

- **`ADD id p w`** — insert a node with key $(p, -\text{id})$ and weight $w$, update `subtree_sum` along the path. Time $O(\log N)$.
- **`DEL id`** — look up the node via the dictionary and delete it from the tree with rebalancing. Time $O(\log N)$.
- **`UPD id p`** — delete the node with the old key and insert it with the new one; the weight is preserved. Time $O(\log N)$.
- **`TOP`** — descend right to the end (maximum key). Time $O(\log N)$.
- **`SUM P`** — descend the tree accumulating sums of right subtrees. Time $O(\log N)$.

## The `SUM P` Query

Walk down from the root. If the current node has priority $p \ge P$, then its entire right subtree has keys larger than the current one and also satisfies the condition — add $\text{subtree\_sum}(\text{right})$ and the node's own weight to the answer, then descend into the left subtree. If $p < P$, the whole left subtree does not match — descend right.

$$
\text{SUM}(P): \quad
\begin{cases}
\text{res} \mathrel{+}= w(v) + \text{subtree\_sum}(\text{right}(v)), & v \to \text{left}(v), \text{ if } p_v \ge P,\\
v \to \text{right}(v), & \text{otherwise.}
\end{cases}
$$

## Correctness

The BST invariant on the key $(p, -\text{id})$ guarantees that the maximum is at the rightmost node, and that all keys with $p \ge P$ form a suffix of the sorted order. The `subtree_sum` invariant guarantees that adding the right-subtree sum accounts exactly for the nodes not yet counted that certainly satisfy the condition. Induction on the tree height yields correctness of both operations.

## Complexity

All operations — `ADD`, `DEL`, `UPD`, `TOP`, `SUM` — run in $O(\log N)$ for a balanced tree. Memory is $O(N)$ for nodes and the dictionary. Total: $O(Q \log Q)$ time and $O(Q)$ memory.