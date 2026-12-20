Minimum File Cache Capacity
A thumbnail service generates several resolutions of each photo. Each job reads the entire source file. If the file has been evicted from memory, the service must download it again from remote storage. Given the request log of one job queue, determine how many bytes to reserve for source files so that each file is downloaded exactly once.

Cache rules
The cache starts empty. Requests are processed sequentially in log order. A hit makes the requested file the most recently used file. On a miss, the service downloads the file and, before inserting it, evicts the least recently used file (LRU) repeatedly until the new file fits. The inserted file becomes the most recently used file. An exact fit requires no further eviction.

Every file must fit in full, even if requested only once. File sizes are fixed. Only source files count towards capacity. Metadata and generated thumbnails use no cache space. There are no other accesses or removals.

Find the smallest integer capacity 
 in bytes that makes every repeat request a cache hit. Replaying a long log for every possible capacity would be too expensive.

Input
The first line contains the integer request count 
. Each of the next 
 lines contains two space-separated integers 
 and 
, the file ID and size in bytes for request 
.

Constraints
.
, 
.
IDs may repeat in any order. Equal IDs always have equal sizes. Distinct files may have equal sizes.
Time limit 
 seconds, memory limit 
 MiB.
Output
Print a single integer 
 without units. Print 
 for an empty log. A solution always exists because all distinct files can be stored together. The answer can be as large as 
 bytes.

Example
Input

7
1 4
2 3
1 4
3 5
3 5
1 4
2 3
Output

12
Between the two requests for file 
, files 
 and 
 are accessed. Keeping file 
 requires 
 bytes. With 
 bytes, inserting file 
 at step 
 evicts file 
. With 
 bytes, all three files fit.