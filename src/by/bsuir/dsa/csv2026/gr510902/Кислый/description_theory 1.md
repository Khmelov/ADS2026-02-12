# Sliding Window and Monotonic Deques

## Monotonicity and the Two-Pointer Method

Let $f(l, r) = \max_{l \le i \le r} u_i - \min_{l \le i \le r} u_i$ denote the spread of values in the interval $[l, r]$.

The key property of $f(l, r)$ is that it is monotonic under interval expansion. Adding an element can only increase the maximum or leave it unchanged, and can only decrease the minimum or leave it unchanged. Therefore, for any $l' \le l \le r \le r'$, we have

$$f(l, r) \le f(l', r').$$

Two facts follow.

1. If the interval $[l, r]$ is stable ($f(l, r) \le D$), then every subinterval of it is also stable.
2. Let $l^*(r)$ be the smallest valid left endpoint for a fixed right endpoint $r$. When the right endpoint advances from $r$ to $r+1$, the smallest valid left endpoint stays in place or moves to the right, so $l^*(r) \le l^*(r + 1)$.

These properties allow us to maintain the window $[l, r]$ using two pointers. The right pointer $r$ advances from $1$ to $N$, and the left pointer $l$ moves to the right only when the invariant $\max_{l \le i \le r} u_i - \min_{l \le i \le r} u_i \le D$ is violated.

## Maintaining the Minimum and Maximum in Amortized $O(1)$ Time

To retrieve the minimum and maximum of the current window $[l, r]$ efficiently, we maintain two monotonic double-ended queues (`deque`) that store element indices.

- `max_dq` stores candidate indices for the maximum. Their corresponding values `u[idx]` strictly decrease from front to back. The front index `max_dq[0]` points to the current maximum.
- `min_dq` stores candidate indices for the minimum. Their corresponding values `u[idx]` strictly increase from front to back. The front index `min_dq[0]` points to the current minimum.

When adding a new index $r$, perform the following steps.

1. Remove every index $j$ with $u_j \le u_r$ from the back of `max_dq`, then append $r$. Each removed index can be discarded because the new value is at least as large and will leave the window later.
2. Similarly, remove every index $j$ with $u_j \ge u_r$ from the back of `min_dq`, then append $r$.
3. While `u[max_dq[0]] - u[min_dq[0]] > D`, advance the left endpoint with $l \leftarrow l + 1$ and remove any indices smaller than $l$ from the fronts of both deques.
4. Update the answer using `ans = max(ans, r - l + 1)`.

## Complexity and Edge Cases

- **Time complexity.** Each index from $1$ to $N$ is inserted into each deque exactly once and removed at most once. The left pointer $l$ also advances at most $N$ times in total. The overall time complexity is $O(N)$. *(An alternative solution using a multiset, a `TreeMap`, or two heaps runs in $O(N \log N)$ time and also fits the constraints.)*
- **Space complexity.** The array of values and the two deques each hold at most $N$ elements, so the space complexity is $O(N)$.
- **Edge cases and data types.** Since $N \ge 1$, an interval of length $1$ always exists and has a spread of $0 \le D$, so the answer is always at least $1$. The difference between two values in the range from $0$ to $10^9$ fits in a signed 32-bit `int`. In statically typed languages, keep the ranges of intermediate results in mind to avoid overflow.