# Theory: Ordered Set and Maintaining Sums over Arcs

**Model.** The tokens, ordered by position, split the ring into arcs. Each arc belongs to the token at its end, and all the arcs together contain exactly $R$ positions. The owner of a key is found by the operation "smallest token not less than $k$" (`ceilingKey` in a `TreeMap`, `lower_bound` in C++). If there is none, the smallest token on the ring is taken.

**Load without recomputation.** When a token is added at position $p$, only two arcs change: the arc of the successor $s$, which used to be $(q, s]$, splits into $(q, p]$ for the new token and $(p, s]$ for the successor. So it is enough to subtract the successor's old arc length, add its new one, and add the new token's arc length to the load of its node. Removal is the same in reverse: the arc goes to the successor. Node loads are kept in a hash map, so `LOAD` is a single lookup.

**Edge cases.** The length of an arc $(a, b]$ is computed as $(b - a) \bmod R$, and for $a = b$ it equals $R$: this accounts for a ring with a single token. Adding the first token and removing the last one are handled separately: the node's load changes by $\pm R$. The previous and next tokens are searched cyclically.

**Complexity.** Each operation takes $O(\log N)$ time, where $N$ is the number of tokens on the ring, and memory is $O(N)$. All values are at most $R \le 10^9$, but loads are stored in `long` so that summing needs no overflow thinking.