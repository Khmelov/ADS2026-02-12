Which files must fit together?
Let 
 and 
 be consecutive occurrences of file 
 in its request history. Let 
 be the set of distinct files accessed strictly between them. A hit at step 
 is equivalent to


where 
 is the size of file 
. While 
 remains cached, LRU cannot evict a more recently used file before it. Hence a hit requires all files in 
 to be present as well. Conversely, if the sum fits, evicting only files older than 
 always frees enough space at every intermediate step. Repeated accesses to a file in 
 do not increase the sum.

Take the maximum of these bounds and all individual file sizes. A smaller capacity violates at least one requirement, while this maximum satisfies all of them. Initialize the maximum to 
 for an empty log.

Computing the sum
Scanning the intervals directly can take 
 time. Use a Fenwick tree over log positions. The invariant before step 
 is that each file seen so far has exactly one nonzero entry equal to its size at its most recent request position. Let 
 be the total weight and 
 the prefix sum through position 
, with 
.

For a new file, consider its size as a candidate answer and add it to 
.
For a repeat with previous position 
, consider 
 before removing the old entry. This suffix includes the file itself and exactly one entry per file in 
. Remove the entry at 
.
Record the size at 
 and update the last position. This restores the invariant.
Each request takes a constant number of 
 operations. Total time is 
 and space is 
. Use long for sums.