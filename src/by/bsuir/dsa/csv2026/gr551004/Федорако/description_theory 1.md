# Brief Theory

## Key Model

The problem reduces to maintaining an array \(a_1, \dots, a_N\) under two operations:
1. Range XOR: \(a_i \leftarrow a_i \oplus m\) for \(i \in [l, r]\).
2. Range XOR-sum query: \(\bigoplus_{i=l}^{r} a_i\).

## Invariant and Data Structure

Use a segment tree with lazy propagation (or two Fenwick trees for XOR).

Each node stores:
- `xor_sum` — XOR of all elements in the segment;
- `lazy_mask` — pending inversion mask to apply to children.

When applying mask \(m\) to a node of length \(len\):
\[
\text{xor\_sum} \leftarrow \text{xor\_sum} \oplus (m \text{ if } len \text{ is odd, else } 0)
\]
\[
\text{lazy\_mask} \leftarrow \text{lazy\_mask} \oplus m
\]
This holds because \((x_1 \oplus m) \oplus (x_2 \oplus m) \oplus \dots = (\bigoplus x_i) \oplus (m \text{ for odd } len)\).

## Correctness Justification

1. **Associativity and commutativity of XOR:** order of mask applications does not matter; applying the same mask twice cancels out (\(m \oplus m = 0\)).
2. **Lazy propagation:** the mask is applied to the whole node and pushed to children only when needed. Invariant: the node's `xor_sum` is always correct with respect to all applied masks.
3. **Query:** for partial coverage, the mask is pushed down, after which the query correctly aggregates children.

## Complexity

- Time per query: \(O(\log N)\).
- Total time for \(Q\) queries: \(O(Q \log N)\).
- Memory: \(O(N)\).

Naive \(O(NQ)\) for \(N = Q = 2 \cdot 10^5\) requires \(4 \cdot 10^{10}\) operations and exceeds the time limit.