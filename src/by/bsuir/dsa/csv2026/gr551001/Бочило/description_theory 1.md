# Brief Theory

Initially, disk $i$ has $c_i$ bytes available. A request for $x$ bytes reserves the full amount on one disk. Among the disks with enough space, choose the one with the lowest number. Scanning the disks in order takes up to $N$ checks per request. If the maximum available space in a group of consecutive disks is below $x$, the entire group can be skipped. A segment tree stores these maxima and lets us update them when the available space on one disk changes.

A segment tree leaf stores the current available space on one disk. An internal node stores the maximum over its range. The reference implementation pads the tree to a power of two. Padding leaves contain zero and cannot satisfy a request because $x \ge 1$.

If the root maximum is less than $x$, no disk qualifies. Otherwise, descend from the root. If the left child's maximum is at least $x$, the left range contains a qualifying disk, and every disk in that range has a lower number than any disk on the right. Move left. Otherwise, no disk on the left qualifies, so move right. At every step, the current range contains the lowest-numbered qualifying disk. The leaf gives the answer.

For each successful request, store the disk number and reservation size by operation number. Creating or releasing a reservation changes the available space on one disk. Update its leaf and recompute maxima on the path to the root. All other ranges keep their previous values, so the tree invariant holds before the next operation.

## Worked example

Starting with $[5, 7, 4]$ bytes available, the first three requests for $4$, $5$, and $4$ bytes select disks $1$, $2$, and $3$, respectively. This leaves $[1, 2, 0]$. The next request for $3$ bytes fails immediately because the root maximum is $2$.

Operation `2 1` releases the reservation created by the first operation. It returns $4$ bytes to disk $1$, giving $[5, 2, 0]$. For the next request for $3$ bytes, the search enters the left range, where the maximum is $5$, and then reaches disk $1$.

## Complexity

Building the tree takes $O(N)$ time. Checking the root takes $O(1)$, and descent and point updates take $O(1+\log N)$ per operation. The total running time is $O(N+Q(1+\log N))$. The tree and reservation records use $O(N+Q)$ memory.