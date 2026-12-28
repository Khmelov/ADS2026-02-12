# Sliding Window

How many orders did the store receive in its busiest five seconds of the day? A tempting approach is to divide the day into five-second intervals and pick the busiest one.

Try this on the sample log. Orders arrived at seconds $10, 58, 59, 60, 60, 62, 63$. We count two orders from second $55$ through $59$ and four from $60$ through $64$. Yet starting at second $58$ gives us five orders — $58, 59, 60, 60, 62$. The boundary between two intervals cuts right through the burst.

How can we let the interval start at any second without counting the same orders over and over?

## Which orders can we forget?

Suppose we have just processed the order at second $62$. Our *window* covers seconds $58$ through $62$. The next order arrives at second $63$, so the window now covers seconds $59$ through $63$. One order drops out and one comes in. We have already counted the other four.

> Two orders that arrive at least $K$ seconds apart cannot fit in the same window of $K$ consecutive seconds.

Why “at least”? The difference between $58$ and $63$ is exactly $5$, but the list $58, 59, 60, 61, 62, 63$ contains six seconds. We can safely forget the order at second $58$. Every subsequent timestamp will be at least as large as the current one.

## Two pointers

Let $r$ be the index of the current order and $l$ the index of the earliest order we still count. Since the log is sorted, we only need to check the two endpoints. Orders $l$ through $r$ fit in one window if and only if

$$
t_r-t_l+1 \le K.
$$

Start with $l=1$ and advance $r$ from $1$ through $N$. While $t_r-t_l \ge K$, increase $l$ by one. The window now contains $r-l+1$ orders. Keep the largest count seen so far. For an empty log, the answer is zero.

**Why do we find the maximum?** After advancing the right pointer and dropping expired orders, $l$ is the earliest order that still fits in a window with $r$. This is the algorithm’s invariant.

Take any interval containing the maximum number of orders. When we reach its last order, its first order will still be in the window. We therefore count them all. We cannot overestimate the answer either, since all the orders we count fit in $K$ seconds starting at second $\max(0,t_r-K+1)$.

## How many times does the left pointer move?

It can cross almost the entire log in a single step. Suppose all orders except the last arrive in the morning and the final one arrives in the evening. With $K=5$, we drop $N-1$ orders at once.

But we can never drop any of them again. Each pointer advances at most $N$ times over the entire scan, so the running time is $O(N)$. The timestamp array takes $O(N)$ space, and the scan itself uses $O(1)$ extra space.
