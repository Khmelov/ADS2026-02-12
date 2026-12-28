---
title: LRU Cache
weight: 1
authors:
- Nikita Nekhviadovich
created: 2026
---

A *cache* is a fast memory of limited size that stores the results of recent requests. When it runs out of space, we have to decide which entry to remove. The *LRU* (Least Recently Used) policy removes the one that has not been accessed for the longest time, assuming that recently used data will be needed again soon.

## Naive Solution

We can keep the keys in a list ordered by last access and find each new key with a linear scan. A single request then costs $O(K)$, and the whole stream costs $O(N \cdot K)$. With $N = K = 2 \cdot 10^5$ this is up to $4 \cdot 10^{10}$ operations, which is too slow.

## Hash Table and Doubly Linked List

We need to perform three actions quickly:

1. check whether a key is in the cache;
2. make a key the most recently used one;
3. remove the least recently used key.

To do this, we combine two structures:

* a *doubly linked list* keeps the keys from the least to the most recently used;
* a *hash table* maps each key to a pointer to its node in the list.

On a hit, the node is moved to the end of the list. On a miss, the new key is appended to the end, and if the cache was already full, the key at the front is removed from both the list and the table.

Each action takes $O(1)$ on average, so the total complexity is $O(N)$ time and $O(\min(N, K))$ memory.

## Built-in Structures

* **C++:** `std::list` together with `std::unordered_map`; a node is moved with `splice`, and iterators stay valid.
* **Java:** `LinkedHashMap` with `accessOrder = true`.
* **Python:** `collections.OrderedDict` with `move_to_end` and `popitem(last=False)`.

## Misses and Evictions

While the cache is not full, each miss increases its size by one. Once it is full, each miss causes exactly one eviction, and the size stays the same. So if $M$ is the number of misses, the number of evictions is

$$
E = \max(0, M - K)
$$

## Hash Table Collisions

The $O(1)$ bound holds only *on average*. If many keys fall into the same bucket, lookups slow down, and such a test can be built against a known hash function (for example, the default one of `std::unordered_map` in popular implementations). The defence is a hash function with a random parameter that the test author does not know.