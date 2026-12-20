# Algorithm Idea

The solution uses a Segment Tree with Lazy Propagation and coordinate compression.

First, all interval boundaries are collected, sorted, and duplicates are removed. The timeline is then divided into elementary segments between consecutive coordinates.

The segment tree stores the maximum total load for each range. Adding a reservation increases the load by \(X\), while removing it applies the reverse update using \(-X\). Each query returns the maximum load within the specified interval.

Lazy Propagation allows efficient range updates without processing every element individually.

# Complexity

- Coordinate compression: \(O(Q\log Q)\).
- Adding, removing, and querying: \(O(\log Q)\).
- Overall time complexity: \(O(Q\log Q)\).
- Space complexity: \(O(Q)\).

The `long` data type is used to prevent integer overflow.