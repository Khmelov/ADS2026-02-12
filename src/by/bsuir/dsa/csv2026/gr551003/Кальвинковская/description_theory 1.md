# Brief Theory

### Problem Model

This is the 0/1 Knapsack problem. Each subscription is a separate
item: - the item's weight is the subscription price `c_i`; - the item's
value is the usefulness score `u_i`; - the knapsack capacity is the
budget `B`.

Let `dp[b]` be the maximum usefulness obtainable from the subscriptions
processed so far with a total price of at most `b`.

Initially, `dp[b] = 0` for every `0 ≤ b ≤ B`, because selecting no
subscriptions gives zero usefulness.

For each subscription with price `c` and usefulness `u`, iterate over
budgets in descending order, from `B` down to `c`, and apply:

\[ dp\[b\] = `\max`{=tex}(dp\[b\], dp\[b-c\] + u). \]

The first option skips the current subscription. The second option
selects it and uses the remaining budget `b-c` for previously processed
subscriptions.

### Why the Budget Must Be Iterated in Descending Order

Descending iteration ensures that `dp[b-c]` still represents a state
formed using only previously processed subscriptions. It has not yet
been updated using the current subscription. Thus, the current
subscription cannot be selected more than once.

If budgets were processed in ascending order, an update made for the
current subscription could be reused later in the same iteration. That
would turn the problem into the unbounded knapsack variant.

### Correctness

After processing the first `i` subscriptions, `dp[b]` stores the maximum
usefulness achievable with a budget of at most `b`.

Base case: before processing any subscriptions, the only possible
selection is empty. Its usefulness is zero, matching the initial DP
values.

Transition: an optimal selection among the first `i` subscriptions
either excludes subscription `i` or includes it. If it excludes the
subscription, the best value is the previous `dp[b]`. If it includes the
subscription, it gains `u_i`, and the remaining subscriptions must fit
into budget `b-c_i`; the best value is therefore `dp[b-c_i] + u_i`.
Taking the maximum of these two options gives the optimal value.
Descending iteration ensures that subscription `i` is counted at most
once.

Therefore, after all `N` subscriptions have been processed, `dp[B]` is
the required answer.

### Complexity

-   **Time:** `O(N · B)` --- at most `B + 1` states are considered for
    each subscription.
-   **Auxiliary space:** `O(B)` --- a single DP array is maintained.

With `N ≤ 200` and `B ≤ 200 000`, the algorithm performs at most
approximately `4 · 10^7` transitions, which fits the given constraints.