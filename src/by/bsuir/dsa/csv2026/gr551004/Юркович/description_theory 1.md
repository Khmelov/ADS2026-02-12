## Segment Tree for Bracket Subsequences

A naive scan for each query takes $O(N \cdot M)$ time, which is too slow for $N, M \le 10^5$. To achieve $O((N + M) \log N)$, we use a **Segment Tree** where each node stores a triple:

$$\text{Node} = (m,\; o,\; c)$$

* $m$ (`matched`) — number of balanced `L...R` pairs inside the segment;
* $o$ (`open_L`) — number of unmatched `L` characters remaining in the segment;
* $c$ (`close_R`) — number of unmatched `R` characters remaining in the segment.

### Base Cases (Leaves)
* For `L`: $(0, 1, 0)$
* For `R`: $(0, 0, 1)$

### Merging Two Nodes
When merging a left segment $A = (m_1, o_1, c_1)$ and a right segment $B = (m_2, o_2, c_2)$, unmatched `L`s from the left can pair up with unmatched `R`s from the right:

$$k = \min(o_1, c_2)$$

The merged node is computed as:

$$m = m_1 + m_2 + k$$
$$o = o_1 + o_2 - k$$
$$c = c_1 + c_2 - k$$

### Tree Example for `RLRL`

```text
          [1..4]: "RLRL"
         (m=1, o=1, c=1)
          /           \
   [1..2]: "RL"     [3..4]: "RL"
  (m=0, o=1, c=1)  (m=0, o=1, c=1)
     /      \         /      \
   "R"      "L"     "R"      "L"
 (0,0,1)  (0,1,0) (0,0,1)  (0,1,0)
```

Merging `[1..2]` and `[3..4]` creates $k = \min(1, 1) = 1$ new pair (`L` at index 2 with `R` at index 3). The maximum balanced subsequence length for a queried range is $2 \cdot m$.