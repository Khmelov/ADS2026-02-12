Segment Tree with Lazy Propagation

A segment tree is a data structure designed to process queries over contiguous ranges of an array efficiently. Each tree node represents a specific segment and stores the maximum value among the elements in that segment.

To make range updates more efficient, the Lazy Propagation technique is used. Instead of modifying every element in the selected range, the corresponding tree node is updated, and the pending operation is stored in a special lazy field. This postpones changes to child nodes until they are needed for a subsequent query or update.

When accessing child nodes, the pending update is transferred to them using the push operation. After processing the children, the parent node is recalculated as the maximum of its children's values.

The solution supports two operations:

Range update: add a specified value to every element in a given range.

Maximum query: find the maximum value within a given range.

Building the segment tree takes (O(N)) time, while each range update and maximum query takes (O(\log N)) time. The memory complexity is (O(N)).

Therefore, a segment tree with lazy propagation provides an efficient way to perform range modifications and retrieve information about array segments without traversing every element.