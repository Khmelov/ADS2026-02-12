## Disjoint-set union

Store the groups in a disjoint-set union structure (DSU). At each root, store the group's size and its number of validation records. The group is mixed if its validation count is greater than zero and less than its size.

A mixed group contributes its validation count to the first total and one to the second total. Every other group contributes zero to both. Initially, all groups contain one record, so both totals are zero.

For each pair, find the roots of both records. If the roots match, print the current totals. Otherwise, subtract the two old groups' contributions, merge them, and add the new group's contribution. This gives the exact totals because only the groups in the merge have changed.

Union by size and path compression take `O(n + m * α(n))` time, where `α` is the inverse Ackermann function. The solution uses `O(n)` additional space.
