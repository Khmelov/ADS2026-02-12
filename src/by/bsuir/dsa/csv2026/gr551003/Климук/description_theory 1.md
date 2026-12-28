## Data Structure: Priority Queue

The solution uses a binary Min-Heap.

Each task is stored as a pair:

$$
(time, id)
$$

Tasks are ordered first by scheduled time and then by identifier. Therefore, the heap root always contains the task with the smallest scheduled time, breaking ties by lexicographically smaller identifiers.

### Main Idea

Two data structures are used:

1. **Min-Heap** — stores added tasks and provides efficient access to the task with the smallest priority.
2. **Hash Table of Active Tasks** — stores identifiers of tasks that have not been cancelled or completed.

When a task is added, it is inserted into the heap and marked as active.

When a task is cancelled, its identifier is removed from the hash table. There is no need to physically remove the element from the heap.

During a `POLL` operation, the algorithm examines the heap root. If the task is no longer active, it is removed from the heap. This check is repeated until an active task reaches the root or the heap becomes empty.

If the task's scheduled time exceeds `now`, the task remains in the queue and the operation outputs `-`.

Otherwise, the task is extracted from the heap, removed from the active-task table, and printed.

### Algorithm Invariant

Every task that is still active appears exactly once in the heap and is also present in the active-task hash table.

The heap may additionally contain cancelled tasks. These are considered stale entries and are removed whenever they reach the heap root.

### Correctness Proof

The Min-Heap guarantees that the smallest pair $(time, id)$ is always at its root.

If the root is inactive, removing it cannot affect the answer because a cancelled task must never be selected.

After all stale entries have been removed, the root contains the active task with the earliest scheduled time, breaking ties by the smallest identifier.

If its time does not exceed `now`, this task is the correct result of the `POLL` operation.

If its time exceeds `now`, every other active task has an equal or greater scheduled time. Therefore, no available task exists.

Thus, the algorithm always selects the correct task or correctly reports that no task is available.

### Complexity Analysis

Let $Q$ be the total number of operations.

- `ADD`: $O(\log Q)$;
- `CANCEL`: $O(1)$ on average;
- `POLL`: $O(\log Q)$ amortized.

Each task is inserted into the heap once and removed from it at most once. Therefore, the total processing time is:

$$
O(Q \log Q)
$$

Memory complexity:

$$
O(Q)
$$

Lazy deletion eliminates the need to search for arbitrary elements inside the heap or rebuild it after every cancellation.