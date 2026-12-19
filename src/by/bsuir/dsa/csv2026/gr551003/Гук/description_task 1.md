# Free Descriptor and Byte Limit with Priority Eviction

Design and implement a data structure for managing a pool of descriptors and allocated memory with support for priority-based eviction.

The system has two global limits:
* N — the maximum number of active descriptors (slots);
* B — the maximum total amount of memory in bytes that can be occupied by all active objects.

Each incoming object is characterized by:
* `id` — a unique integer identifier;
* `size` — the size in bytes (1 <= `size` <= B);
* `priority` — an integer priority (higher values indicate higher priority).

Initially, the pool is empty: all N descriptors are free, and the occupied memory is 0.

### Operation Processing Rules

The system sequentially processes Q queries of two types:

1. **Adding an object (`ADD id size priority`)**
   The object attempts to acquire 1 free descriptor and `size` bytes of memory.
   * If there are not enough free descriptors (all N are occupied) **or** not enough free memory (current occupied memory + `size` exceeds B), the system checks whether **eviction** is possible.
   * Only objects with a priority **strictly lower** than the new object's priority (`existing.priority < priority`) are eligible for eviction.
   * Among the eligible objects, those with the **lowest** `priority` are selected first; in case of ties, the object added to the pool **earliest** (FIFO) is evicted first.
   * If the sum of currently free resources and the resources that can be reclaimed from objects with `existing.priority < priority` is sufficient to accommodate the new object (after eviction, at least 1 descriptor is free and the remaining occupied memory plus `size` does not exceed B), eviction proceeds until at least 1 descriptor is free and enough memory is available, after which the new object is added.
   * Otherwise, the state of the pool remains unchanged and the object is rejected.

2. **Releasing an object (`FREE id`)**
   * If an object with identifier `id` is currently in the pool, it is removed, freeing 1 descriptor and `size` bytes of memory.
   * If no object with such `id` is in the pool, the query is ignored.