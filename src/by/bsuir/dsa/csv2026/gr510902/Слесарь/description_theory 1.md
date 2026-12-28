## Data Model

At any moment, unfulfilled orders form two sides of the order book:

* **buy side (`BUY`)**, ordered by $(-\text{price}, t)$ — higher price first, breaking ties by earlier arrival timestamp $t$;
* **sell side (`SELL`)**, ordered by $(\text{price}, t)$ — lower price first, breaking ties by earlier arrival timestamp $t$.

To access the highest-priority opposing order in $O(1)$ peek time, we maintain two binary heaps (`PriorityQueue`): a max-heap for buy orders and a min-heap for sell orders, alongside a hash map `id -> Order` storing each active order's current `remaining` quantity.

## Lazy Deletion and Invariant

Removing an arbitrary order by `id` from the middle of a binary heap takes $O(N)$ time, causing $O(N^2)$ worst-case complexity under heavy `CANCEL` traffic. Instead, we use **lazy deletion**:

1. On `CANCEL id`, the order is removed from the active hash map and its `remaining` field is set to `0` in $O(1)$, without removing it from the heap immediately.
2. Whenever we inspect the top of a heap (during order matching or when querying `bestBid` / `bestAsk` at the end), we pop and discard any dead entries with `remaining == 0`.

**Correctness Invariant:**

* Before processing any new event, the following strict inequality holds whenever both sides are non-empty:

$$
\text{bestBid} < \text{bestAsk}
$$

* Heap ordering depends only on $(\text{price}, t)$, never on `remaining`, so a partial fill does not alter an order's priority and requires no heap re-insertion.
* Once dead entries at the root are popped, the heap top is guaranteed to be the highest-priority active order by price-time priority.

## Complexity

* **Time:** Each of the at most $N$ orders is pushed onto its heap at most once and popped at most once (either upon full fill or during lazy cleanup). Hash map lookups/removals take expected $O(1)$ and heap operations take $O(\log N)$, giving $O(N \log N)$ total time.
* **Space:** At most $N$ order objects are stored across the heaps and hash map, so memory usage is $O(N)$.
* **Integer Width:** With $N \le 2 \cdot 10^4$, $\text{price} \le 10^6$, and $\text{qty} \le 5 \cdot 10^8$, `totalUnits` can reach $5 \cdot 10^{12}$ and `totalTurnover` can reach $5 \cdot 10^{18}$, overflowing 32-bit `int` and requiring 64-bit integers (`long` / `long long`).