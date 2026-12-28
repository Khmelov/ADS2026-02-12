# Segment Tree

## Why do we need segment trees?

When developing server monitoring systems, it is often necessary to analyze load indicators over certain time intervals. For example, an administrator may need to find the maximum number of requests per second over the last few minutes.

If all measurements are stored in an array, the maximum value on a given interval can be found by simple brute force. However, with a large number of measurements and queries, this approach becomes slow.

Suppose there is an array of N elements and Q queries need to be performed. If each query requires scanning the entire array, the total complexity can reach the order of N multiplied by Q.

With N and Q up to 200000, this can lead to too long a program running time.

To solve such problems, a data structure called a segment tree is used.

## Basic idea

A segment tree is a binary tree in which each node is responsible for a certain contiguous interval of the original array.

In our problem, each node stores the maximum load value on the corresponding interval.

For example, consider the array:

A = [3, 8, 2, 6, 5, 9, 1, 4]

The root node is responsible for the entire array from the first to the eighth element and stores the maximum value 9.

Then the interval is divided into two parts:

- the left part — from the first to the fourth element;
- the right part — from the fifth to the eighth element.

Each of these parts is also divided in half. The process continues until each node is responsible for a single element.

Thus, the tree stores information not only about individual elements but also about the maxima of whole ranges.

For any node responsible for the interval from L to R, its value equals the maximum value of the array A on that interval.

If a node is a leaf, it stores the value of a single array element.

If a node has two children, its value equals the maximum of the values of those two children.

Here the left and right children are stored in the array at indices 2v and 2v+1, where v is the index of the parent node.

## Building the tree

Building starts from the root node, which is responsible for the entire array.

To split the interval from L to R, the middle is computed: M equals the integer part of the sum of L and R divided by two.

After that, two child intervals are created: from L to M and from M+1 to R.

If L equals R, no further splitting is needed: the node receives the value of the corresponding array element.

After the child nodes are created, the parent receives the maximum of the two values.

For example, for the array [3, 8, 2, 6]:

- the maximum on the interval from the first to the second element is 8;
- the maximum on the interval from the third to the fourth element is 6;
- the maximum on the entire interval from the first to the fourth element is 8.

Each array element participates in creating one leaf, and the number of internal nodes is of order N.

Therefore, building the tree takes time of order N.

## Range maximum query

One of the main advantages of a segment tree is the ability to quickly find the maximum on an arbitrary interval.

Consider a query on the interval from the second to the sixth element.

To process it, the tree checks which of the stored intervals are fully contained in the queried interval.

Three situations are possible:

1. The current interval is fully contained in the queried interval. The stored maximum can be used immediately.
2. The current interval does not intersect the queried interval. It does not affect the result.
3. The current interval partially intersects the queried interval. Its child nodes must be checked.

As a result, the required interval is represented by several non-overlapping intervals of the tree.

The answer is computed as the maximum among the values of these intervals.

Since the height of a balanced segment tree is of order log N, a maximum query is performed in time of order log N.

## Updating an element value

In monitoring systems, measurements may be corrected. For example, if a value of 150 was previously recorded, and after reprocessing the data it turns out that the correct value is 500, the corresponding element must be updated.

When an element is changed, there is no need to rebuild the entire tree.

It is enough to find the leaf responsible for the position being changed, replace its value, and recompute the values of all nodes on the path from that leaf to the root.

For each node, its value is recomputed as the maximum of the values of its two children.

The number of changed nodes does not exceed the height of the tree.

Therefore, the update operation also takes time of order log N.

## Why does the algorithm work correctly?

The correctness of the segment tree is based on the following invariant: each node always stores the maximum value among the array elements belonging to its interval.

During tree construction, the invariant holds for leaves, since each leaf contains the value of the corresponding element. For internal nodes, it holds because of computing the maximum of the two child nodes.

When an element is changed, the corresponding leaf is updated, and then all its ancestors are recomputed. Therefore, the invariant is preserved after every operation.

During a query, the required interval is split into several non-overlapping intervals that fully cover the original interval. The maximum among these intervals coincides with the maximum of the entire queried interval.

Thus, the algorithm always returns the correct value of the maximum load.

## Complexity analysis

For our problem, three main operations are used:

| Operation | Time complexity |
|---|---|
| Building the tree | order N |
| Updating an element | order log N |
| Finding the maximum | order log N |

When processing Q operations, the total time complexity is of order N plus Q multiplied by log N.

To store the tree, an array of size 4N is used, so the additional memory is of order N.

With constraints N and Q up to 200000, this approach allows a large number of measurements and queries to be processed efficiently.

## Advantages and limitations

The main advantage of a segment tree is that it simultaneously supports updating individual elements and fast interval queries.

Unlike simple brute force, which in the worst case requires time of order N per query, a segment tree performs this operation in time of order log N.

However, the structure requires additional memory and a more complex implementation compared to a plain array.

Also, a segment tree is not always necessary: if the data does not change and only one query is needed, simple brute force is sufficient.

In our problem, a segment tree is justified by the large number of queries and the ability to modify previously obtained measurements.