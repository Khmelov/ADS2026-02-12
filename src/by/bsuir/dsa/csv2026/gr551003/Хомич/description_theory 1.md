At first glance, our problem suggests a straightforward idea: at every step, pick the **two smallest files**, merge them, and put the result back. It sounds simple, yet there are a few practical subtleties around it.

First, this is a **greedy algorithm**. At each step we make a locally optimal choice, aiming for a globally minimal total load. Why does it work here? When we merge two files of sizes $A$ and $B$, the new file has size $A + B$. If it later takes part in $k$ more merges, its weight gets added to the total $k$ more times. So it makes sense to merge small files early while their sizes are small, and keep large files for later so big numbers aren't repeatedly added.

## Why Linear Scans or One-Off Sorting Aren't Enough

If we scan all remaining files on each step to find the two smallest ones, one step takes $O(N)$ time. Across $N - 1$ merges, that becomes $O(N^2)$. For $N \le 2 \cdot 10^5$, that's roughly $4 \cdot 10^{10}$ operations — easy Time Limit Exceeded (`TL`).

Sorting the array once at the start isn't enough on its own either: after merging two files, a new file of size $A + B$ appears, and we still need a way to keep picking current minimums fast.

## Binary Heap

A **binary heap** (min-heap / priority queue) fits this nicely:

* Each node's value is at most the values of its children, and the tree height is $\Theta(\log N)$.
* Peeking the minimum takes $O(1)$, while popping the minimum or pushing a new element takes $O(\log N)$ via sifting up and down (or using built-in structures like `priority_queue` / `heapq`).

Overall complexity:

* **Time:** $O(N \log N)$ — building the heap plus $N - 1$ merge steps, where each pop/push takes $O(\log N)$. For $N \le 2 \cdot 10^5$, this runs well within time limits.
* **Space:** $O(N)$ to store the elements in the heap.

One practical detail to watch out for: file sizes can reach $10^9$ and $N$ can be up to $2 \cdot 10^5$, so the total load can easily exceed $2^{31} - 1$. In languages like C++ or Java, use a 64-bit integer type (`long long` / `long`) to avoid integer overflow and `WA`.
