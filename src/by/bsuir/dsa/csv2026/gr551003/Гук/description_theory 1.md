---
title: Priority Eviction under Dual Resource Limits
weight: 2
---

When managing a constrained pool of objects across two resources simultaneously—the number of slots (descriptors) and memory volume—a naive linear scan over all active elements on every insertion quickly hits quadratic $O(Q \cdot N)$ time complexity. Under large constraints, this will inevitably result in a Time Limit Exceeded (`TL`) verdict.

The core subtlety of the problem is that **only elements with a priority strictly lower than the incoming one can be evicted**, and victims must be selected using a composite key: first by the **lowest `priority`**, and on ties by the **earliest insertion time** (arrival order). Furthermore, if available resources remain insufficient even after removing all eligible lower-priority objects, the pool state must remain untouched and the entire request must be rejected.

## Suitable Data Structures

To efficiently locate eviction candidates and maintain up-to-date resource balances, several standard data structures are typically combined:

* **Priority queue / balanced binary search tree (`std::set`, `TreeMap`, or a heap with lazy deletion)** — stores active elements ordered by the `(priority, arrival_order)` key. This allows fast retrieval of the element with the lowest priority and earliest insertion timestamp.
* **Hash table (`id -> iterator/descriptor/size`)** — handles `FREE id` queries in $O(1)$ average time and allows instant checks of whether an object with a given `id` is currently active in the pool.
* **Resource counters** — separate variables tracking the number of occupied descriptors and total occupied bytes (using a `64-bit` integer type, since a byte limit up to $10^{12}$ easily overflows a `32-bit` `int`).

An important detail: a `FREE id` query may remove an element before its turn for eviction arrives. Therefore, you should either erase it immediately from all data structures via a stored reference/iterator, or mark it as deleted (lazy deletion) while ensuring resource counters always reflect the true state of the pool.

## Checking Insertion Feasibility Without Rollbacks

A common pitfall in problems of this type is starting to evict low-priority elements one by one, only to realize halfway through that memory or slots are still insufficient. In our model, the pool state must remain unchanged upon rejection.

There are two clean ways to handle this:

1. **Dry-run / prefix check:** estimate how many bytes and slots all active objects with `existing.priority < priority` can free up. If even combined with currently free resources they are not enough, immediately reject the request without deleting anything.
2. **Rollback:** if elements are evicted on the fly and resources still fall short, restore the evicted elements back into the pool and revert the counters.

A dry-run check is usually simpler and less error-prone, especially when the exact sequence of evicted `id`s must be output in order of removal.

## Complexity Analysis

Let $Q$ be the number of queries and $N$ be the descriptor limit. Each object can enter the pool at most once and be removed (either via `FREE` or via eviction) at most once.

* Each `ADD` and `FREE` operation performs a constant number of operations on the underlying data structures, each taking $O(\log N)$ time (or $O(1)$ average time for the hash table).
* The total number of evictions across the entire test case cannot exceed $Q$, yielding an amortized cost of $O(\log N)$ per query.

This gives an overall time complexity of $O(Q \log N)$ and space complexity of $O(N)$ (or $O(Q)$ if tracking all historically seen `id`s, though storing only currently active objects in the pool is sufficient).