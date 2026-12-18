# Browser Cache Management

## Course Topic

Data structures: hash tables and doubly linked lists.

Additional topic: amortized analysis of algorithms.

## Algorithmic Model

Implementing the LRU policy requires efficient resource lookup by identifier, access order updates, insertion of new resources, and removal of the least recently used resources.

When using a simple list, searching for an element may require $O(N)$ time, resulting in $O(N^2)$ worst-case time for processing all requests.

Two interconnected data structures are used to optimize these operations:

- a hash table mapping resource identifiers to nodes of a doubly linked list;
- a doubly linked list storing resources in their last access order.

The first element of the list represents the least recently used resource, while the last element represents the most recently used resource.

The following additional variables are maintained:

- $U$ — the total size of cached resources;
- $M$ — the number of network downloads;
- $T$ — the total amount of network traffic;
- $E$ — the number of cache evictions.

Initially, all variables are equal to zero.

## Solution Algorithm

For each request, perform the following operations:

1. Check whether the resource exists in the hash table.
2. If the resource is found, move its corresponding node to the end of the list and proceed to the next request.
3. Otherwise, increment $M$ by one and increase $T$ by the resource size $s_i$.
4. If $s_i > C$, proceed to the next request.
5. While $U + s_i > C$, remove the first element of the list and its corresponding hash table entry, decrease $U$ by the size of the removed resource, and increment $E$ by one.
6. Insert the new resource into the hash table and at the end of the list. Increase $U$ by $s_i$.

After processing all requests, output $M$, $T$, and $E$.

## Algorithm Invariant

After processing each request, the following conditions hold:

1. The hash table and the doubly linked list contain the same set of resources without duplicate identifiers.
2. Resources in the list are ordered by increasing time of their last access.
3. The variable $U$ equals the total size of all cached resources.
4. The cache capacity constraint is satisfied:

$$
0 \leq U \leq C.
$$

5. The variables $M$, $T$, and $E$ contain the exact values of their corresponding metrics for all previously processed requests.

## Proof of Correctness

The correctness of the algorithm is proved by mathematical induction on the number of processed requests.

**Base case.**

Before the first request is processed, the cache is empty and all counters are equal to zero. Therefore, all invariant conditions hold.

**Inductive step.**

Assume that the invariant holds after processing the first $k$ requests. Consider request $k+1$.

There are three possible cases.

**Case 1. The resource is already cached.**

Its corresponding node is moved to the end of the list because the resource becomes the most recently used one. The cache contents, total occupied space, and statistical metrics remain unchanged.

**Case 2. The resource is not cached and exceeds the cache capacity.**

The resource is downloaded from the network, increasing $M$ and $T$. It is not cached, so the cache contents, access order, occupied space, and eviction count remain unchanged.

**Case 3. The resource is not cached and fits within the cache capacity.**

The algorithm records the network download and sequentially removes elements from the beginning of the list, which are the least recently used resources.

The eviction loop necessarily terminates because resource sizes are positive and the new resource does not exceed the cache capacity.

After the loop terminates, the following condition holds:

$$
U + s_i \leq C.
$$

The new resource is inserted into the hash table and at the end of the list. The occupied space and eviction count are updated correctly.

In all three cases, the invariant is preserved.

Therefore, by mathematical induction, after processing all $N$ requests, the values of $M$, $T$, and $E$ satisfy the problem requirements.

## Time Complexity Analysis

Under standard assumptions about hashing efficiency, hash table lookup, insertion, and removal require $O(1)$ time on average, accounting for amortized resizing costs.

Operations on a known node of a doubly linked list require $O(1)$ time.

A single request may cause multiple resource evictions. However, every eviction corresponds to a previous resource insertion.

Since at most one resource is inserted per request, the total number of insertions $A$ and evictions $E$ satisfies:

$$
E \leq A \leq N.
$$

Consequently, the total processing time is:

$$
O(N + E) = O(N)
$$

on average.

Thus, the nested eviction loop does not result in quadratic complexity. This estimate is based on amortized analysis.

## Space Complexity Analysis

Let $K$ be the maximum number of resources simultaneously stored in the cache.

Each cached resource requires a hash table entry and a doubly linked list node.

The space complexity is $O(K+1)$.

Since $K \leq N$, the worst-case space complexity is $O(N)$ for a nonempty request log.

Neither the entire request log nor the actual contents of the resources need to be stored.

## Integer Type Considerations

The maximum total amount of downloaded data is:

$$
T_{\max} = 2 \cdot 10^5 \cdot 10^9 = 2 \cdot 10^{14}.
$$

Therefore, the cache capacity, occupied space, and total network traffic must be represented using an integer type capable of storing such values, such as a signed 64-bit integer.

## Practical Significance

Combining a hash table with a doubly linked list enables efficient processing of large resource access logs without performing sequential searches through the entire cache.

Measuring cache capacity in bytes accounts for differences in resource sizes, while the calculated metrics allow the evaluation of network download frequency, traffic volume, and cache eviction intensity.

This algorithmic model is applicable not only to browser caching but also to file systems, servers, databases, and other software systems with limited memory resources.