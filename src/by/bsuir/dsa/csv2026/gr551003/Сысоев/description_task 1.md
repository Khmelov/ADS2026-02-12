# Server Cluster Load Monitoring

A server cluster processes computational load reservations. Each reservation is active during a specified time interval and increases the total load on the servers.

Implement a system that supports three types of operations:

- `+ id L R X` — add a reservation with a unique identifier `id`. It increases the total load by `X` throughout the half-open time interval `[L, R)`.
- `- id` — remove a previously added reservation with the given identifier. After removal, its contribution is no longer included in the total load.
- `? L R` — find the maximum total load observed at any moment within the interval `[L, R)`.

Initially, there are no reservations, so the load is zero. All intervals are half-open: the left boundary is included, while the right boundary is excluded. Reservation identifiers are unique, and only existing active reservations can be removed.

For each query, output a single number representing the maximum total load within the specified time interval.

# Constraints

- \(1 \le Q \le 2 \cdot 10^5\), where \(Q\) is the number of operations.
- \(0 \le L < R \le 10^9\).
- \(1 \le X \le 10^6\).
- All identifiers are unique and are never reused.
- Only active reservations can be removed.
- The total load may exceed the range of a 32-bit integer, so a 64-bit integer type must be used.