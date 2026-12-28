# Why Are Photos Loaded Twice?

A user opened a photo, scrolled through a few others, and went back to it. Instead of the photo, they see the loading indicator again. The gallery team wants to find out how much memory would be enough to avoid going back to the server every time the user returns to a photo like this.

## Caching Rules

Every photo takes exactly one slot. A cache of capacity $K$ is initially empty. The application loads photos only when the user requests them.

1. If the photo is already in the cache, the application opens it from memory.
2. If it is not, the application loads the photo from the server. When all $K$ slots are occupied, it evicts the photo that was opened the longest time ago.
3. After any view, the opened photo becomes the most recently used one. The cache never holds two copies of the same photo.

This strategy is called LRU (Least Recently Used).

## Task

For each view, find the smallest integer $K \ge 1$ such that the requested photo is already in the cache right before that view. For the first appearance of a photo, print $0$. This is a special mark meaning that a server load is required for any cache capacity.

Each answer is considered independently. To check a particular $K$, assume the cache had exactly this constant capacity from the very beginning of the log. Cache sizes from previous answers do not affect later views.

## Input

The first line contains the number of views $N$, from $1$ to $500\,000$ inclusive.

The second line contains $N$ integer identifiers in viewing order. Each identifier is in the range from $1$ to $N$. Repetitions are allowed.

## Output

Print one line of $N$ integers separated by spaces, in viewing order.

## Example

Input

7
1 2 3 2 2 4 1

Output

0 0 0 2 1 0 4

The fourth view takes us back to photo $2$. Since the last time, only photo $3$ was opened. Photo $3$ would take one slot, and with two slots photo $2$ would have stayed in the cache. The fifth view opens photo $2$ again, so one slot is enough.

Before the last view of photo $1$, the photos $2, 3, 2, 2, 4$ were opened. There are only three distinct photos among them. With three slots, photo $4$ evicts photo $1$; with four slots, all of them stay in memory. The answer is $4$.

## Where the Fenwick Tree Helps

If for every return we scan the log back to the previous appearance of the photo, two identical long series give quadratic time. Use a Fenwick tree to count distinct photos on a segment.

After the first six views, put a one only on the last appearance of each photo in the already processed part of the log.

Position      1  2  3  4  5  6
Photo         1  2  3  2  2  4
Mark          1  0  1  0  1  1

For the return to photo $1$ we need the marks on positions $2$ through $6$. Their sum is $3$. Photo $1$ itself needs one more slot. After computing the answer, the mark of photo $1$ must be moved from position $1$ to position $7$.

The tree stores marks by view positions. A separate array indexed by photo identifier lets you find a photo's previous position. For more on prefix sums, updates and the expression $i \,\&\, (-i)$, see the article ["Fenwick tree"](https://en.algorithmica.org/hpc/data-structures/segment-trees/#fenwick-trees). The "Definition" and "Implementation" sections are enough for this task.

The required complexity for the whole log is $O(N \log N)$ time and $O(N)$ memory. int is enough for all indices, counters and answers.

## Indexing

The photos and result arrays in Java are zero-indexed. Positions in the tree are numbered from $1$ to $N$. A value of $0$ in the array of last views means that the photo has not appeared yet. An empty segment has sum $0$.

Implement the four methods marked TODO. Input, output and tests are already provided.