# Short Theory

## 1. Weighted Least Connections Strategy

Weighted Least Connections is a request distribution strategy that considers both the number of active connections and server processing capacity.

For each server, the relative load is calculated as:

$$
L_i = \frac{active_i}{capacity_i}
$$

The load balancer selects the server with the lowest relative load. If multiple servers have equal loads, the server with the smallest identifier is selected.

For example, consider two servers:

| Server | Capacity | Active requests | Relative load |
|---|---:|---:|---:|
| 1 | 100 | 20 | 0.2 |
| 2 | 200 | 30 | 0.15 |

Although the second server has more active requests, its relative load is lower.

## 2. Priority Queue

A priority queue (`priority_queue`) is used to efficiently identify completed requests.

It stores pairs:

$$
(finish\_time, server\_id)
$$

where `finish_time` is the request completion time and `server_id` identifies the server processing that request.

The priority queue allows efficient access to the request with the earliest completion time.

Before assigning a new request arriving at time $t$, all events satisfying:

$$
finish\_time \leq t
$$

are extracted. For each such event, the number of active requests on the corresponding server is decreased.

## 3. Ordered Set

An ordered set (`std::set`) is used to select the server with the lowest relative load.

Servers are ordered by two criteria:

1. Increasing relative load.
2. Increasing server identifier when loads are equal.

Whenever a server's load changes, its old entry is removed and a new entry is inserted.

## 4. Fraction Comparison

Floating-point arithmetic is not required to compare relative loads.

Instead of comparing:

$$
\frac{a}{b} < \frac{c}{d}
$$

we can compare:

$$
a \cdot d < c \cdot b
$$

This avoids floating-point rounding errors.

Under the given constraints, the products safely fit into a 64-bit integer type.

## 5. Complexity Analysis

Each server is stored in the ordered set. Every request completion event is inserted into and extracted from the priority queue at most once.

The total time complexity is:

$$
O(S\log S + N\log N + N\log S)
$$

The space complexity is:

$$
O(S+N)
$$