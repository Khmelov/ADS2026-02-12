# Theory in Brief: Sweeping Sorted Intervals

## Idea

Sort the records by left boundary and pass over them once, keeping `next`: the number of the first byte not covered by the records seen so far. Initially `next` $= 0$.

For each record $[l, r]$:

1. if $l >$ `next`, the range $[\texttt{next}, l-1]$ is missing;
2. set `next` $= \max(\texttt{next}, r+1)$.

After the pass, if `next` $< S$, add the range $[\texttt{next}, S-1]$.

## Invariant and Correctness

After a record is processed, all gaps to the left of `next` have been found, and byte `next` is not covered by any record seen so far.

Every later record has a left boundary no smaller than the current one. So if $l >$ `next`, none of them can cover the bytes from `next` to $l-1$. Gaps are separated by at least one received byte, hence each of them is maximal.

The maximum in step 2 is required: the next record may lie entirely inside the previous one.

## Complexity

Sorting takes $O(N \log N)$, the pass $O(N)$, extra memory $O(N)$. The running time does not depend on the file size $S$, whereas marking bytes needs $O(S)$ memory and at least $O(S)$ time.