# Brief Theory

DSU (Disjoint Set Union) stores player clans and supports two main operations:

- `find(x)` — find the leader of the clan containing player `x`;
- `union(a, b)` — merge the clans of players `a` and `b`.

For each player we store:

- `parent[x]` — the parent of vertex `x` in the DSU tree;
- `size[x]` — the clan size if `x` is its leader.

**Path compression.** When finding the leader of `x`, all vertices on the path from `x` to the root are reattached directly to the root. The tree becomes almost flat.

**Union by size.** When merging two clans, the root of the smaller clan is attached to the root of the larger one. Then the tree height is at most \(O(\log n)\).

The amortized complexity of one operation is:

$$
O(\alpha(n)),
$$

where \(\alpha(n)\) is the inverse Ackermann function. In practice \(\alpha(n) \le 4\), so DSU is very fast.

**Answering queries.**

- `size u` — output `size[find(u)]`.
- `same u v` — check `find(u) == find(v)`.
- `max` — keep a separate variable `maxSize`. After a successful union update:
  $$
  \text{maxSize} = \max(\text{maxSize}, \text{size}[\text{newRoot}]).
  $$
- `count` — keep a variable `components`, initially equal to \(n\). After each successful union, when the roots differ, do `components--`.

Total complexity: \(O((n+m)\alpha(n))\) time and \(O(n)\) memory.