---
title: LRU Cache on a Hash Table and a Doubly Linked List
---

An LRU cache holds at most $C$ keys and, when it overflows, evicts the key that has not been accessed for the longest time. Three fast actions are needed: find a key, make a key the most recent one, remove the oldest key.

## Model

- A **doubly linked list** of the keys ordered by recency: the most recent key is at the head, the oldest one is at the tail.
- A **hash table** that maps a key to its node in the list.

The table tells whether a key is in the cache, the list tells whom to evict. The list is doubly linked so that a node can be cut out of the middle in $O(1)$. It is convenient to make it circular with a dummy node `head`: then `head.next` is the most recent key and `head.prev` is the oldest one.

## Operations

```java
boolean get(long key) {
    Node node = map.get(key);
    if (node != null) {            // hit
        remove(node);
        addFirst(node);
        return true;
    }
    if (map.size() == capacity) {  // eviction
        Node oldest = head.prev;
        remove(oldest);
        map.remove(oldest.key);
    }
    node = new Node(key);          // miss
    map.put(key, node);
    addFirst(node);
    return false;
}
```

The operation `DEL k` finds the node through the table and removes the key from both structures.

## Invariant and correctness

After every operation the table and the list contain the same set of keys (the contents of the cache), and the keys in the list go from the head to the tail in decreasing order of the moment of their last `GET`.

Both a hit and a miss put the key at the head, and it really is the most recent one. The order of the other keys does not change. `DEL` removes the key from both structures. So the tail always holds the key with the oldest access, that is, exactly the key that must be evicted by the statement.

## Complexity

The hash table operations take $O(1)$ on average, the list operations take $O(1)$. The whole log is processed in $O(n)$, the memory is $O(\min(n, C))$.

For comparison: an array with a linear search gives $O(n \cdot C)$, which is on the order of $10^{10}$ actions on the maximum input. A hash table "key - access moment" without a list finds the minimum in $O(C)$ on every miss.