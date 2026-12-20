---
title: Request Rate Limiting
weight: 2
---

When developing web services, it is often necessary to limit the number of requests a client can send within a specified time interval. Without controlling the request rate, the server may experience excessive load, resulting in longer request processing times and reduced service availability.

To address this problem, a mechanism called **Rate Limiting** is used. It allows a maximum number of requests that each client may send within a given time interval to be established.

For example, a server may allow each client to send no more than $100$ requests within the last $60$ seconds. If a client exceeds this limit, new requests are temporarily rejected.

One way to implement this mechanism is based on the **Sliding Window** algorithm.

## Sliding Window

Suppose there is a limit of at most $K$ accepted requests from each client within any time interval of length $T$.

When a new request arrives at time $t$, only the previous accepted requests from the same client whose timestamps belong to the interval

$$
(t-T,\ t]
$$

must be considered.

The left endpoint of this interval is excluded, so requests that arrived exactly $T$ time units ago are no longer counted.

Unlike a fixed time window, the boundaries of a sliding window are not tied to predefined points in time. Instead, the window moves forward as new requests arrive.

This prevents a situation in which a client sends a large number of requests near the boundary between two consecutive fixed intervals without technically exceeding the limit.

## Storing Requests

A convenient way to implement a sliding window is to use a hash table (`HashMap`) and a queue (`Queue`).

Each client in the hash table is associated with a separate queue containing the timestamps of its previously accepted requests.

Since the problem guarantees that request timestamps are given in non-decreasing order, the elements in each queue are also ordered by time. Therefore, all requests that have fallen outside the current window are located at the front of the queue.

This allows outdated elements to be removed in amortized constant time, without additional sorting or traversing the entire queue.

## Processing Requests

Suppose a request from a client with identifier $id$ arrives at time $t$. The following steps are performed:

1. Find the corresponding client's queue in the hash table. If the client appears for the first time, create an empty queue.
2. Remove all timestamps $t_j$ from the front of the queue that satisfy the condition

$$
t_j \le t-T.
$$

3. Check the number of remaining elements:
    - If the queue contains fewer than $K$ elements, accept the request (`ACCEPT`) and append its timestamp $t$ to the queue.
    - Otherwise, reject the request (`REJECT`) and leave the queue unchanged.

After outdated elements have been removed, the queue size represents the number of previously accepted requests from that client within the current time window.

It is important that rejected requests are not stored in the queue. They do not consume the available request quota and do not affect the processing of subsequent requests.

## Correctness

Consider the following invariant: before processing each request, the corresponding client's queue contains all and only the timestamps of previously accepted requests that belong to the current time window.

Initially, all queues are empty, so the invariant holds.

When a new request arrives, the algorithm removes all timestamps that do not belong to the interval $(t-T,\ t]$. Since the queue elements are ordered in non-decreasing order, it is sufficient to remove elements from the front until the first timestamp becomes greater than $t-T$.

After that, there are two possible cases:

- If the queue contains fewer than $K$ elements, the current request is accepted. Its timestamp is appended to the queue, and the number of accepted requests in the window does not exceed $K$.
- If the queue already contains $K$ elements, the current request is rejected. The queue remains unchanged, so the limit is still satisfied.

Therefore, the invariant is preserved after processing each request, and the number of accepted requests from any client within every considered time window never exceeds $K$.

Thus, the algorithm correctly determines whether a new request can be accepted without violating the configured limit.

## Complexity Analysis

Let $N$ be the total number of incoming requests.

Each accepted request is appended to a queue exactly once and is subsequently removed from it at most once. Rejected requests are never stored in the queues.

Therefore, the total number of insertion and deletion operations over the entire processing of the request stream does not exceed $O(N)$.

Finding a client's queue in the hash table takes $O(1)$ time on average. Insertion and removal of elements from a queue also take $O(1)$ time.

Hence, we obtain the following complexity bounds:

- **Time complexity:** $O(N)$ on average for processing all requests. The amortized time complexity per request is $O(1)$.
- **Space complexity:** $O(N)$ in the worst case, since up to $N$ timestamps may be stored in the queues simultaneously.

Thus, using a sliding window together with a queue and a hash table makes it possible to efficiently limit the request rate, processing the entire request stream in expected linear time.