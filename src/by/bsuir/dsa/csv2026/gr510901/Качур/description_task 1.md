# Minimum Transfer Window Limit

A file node is preparing to transmit a queue of $N$ files in their arrival order. File $i$ ($1 \le i \le N$) has size $a_i$ megabytes. To avoid opening too many connections and to fit within scheduled network slots, the node transmits files in **contiguous runs**—each transfer window sends a consecutive slice of files without reordering them.

The node has at most $K$ transfer windows. Within a single window, the total size of files transmitted cannot exceed a configurable limit $W$ megabytes. Assume files within a window fit within limit $W$, and splitting a single file across two windows is not allowed.

Find the minimum non-negative integer limit $W \ge 0$ such that all $N$ files can be transmitted in at most $K$ consecutive windows with the sum of file sizes in each window at most $W$. If transmitting all files in at most $K$ windows is impossible (for example, when $K = 0$ and $N > 0$), output `-1`.

## Input Format

The first line contains two integers $N$ and $K$ ($0 \le N \le 2 \cdot 10^5$, $0 \le K \le 2 \cdot 10^5$): the number of files in the queue and the maximum allowed number of transfer windows.

The second line contains $N$ integers $a_1, a_2, \dots, a_N$ ($0 \le a_i \le 10^9$): the file sizes in megabytes. If $N = 0$, the second line may be empty.

## Output Format

Output a single integer: the minimum valid limit $W$, or `-1` if no valid transfer schedule exists.

## Constraints

* $0 \le N \le 2 \cdot 10^5$
* $0 \le K \le 2 \cdot 10^5$
* $0 \le a_i \le 10^9$
* Time limit: 1.0 s
* Memory limit: 256 MB

## Example Explanations

Suppose $N = 5$, $K = 3$, and file sizes are `[10, 40, 20, 30, 50]`:
* With limit $W = 50$, we can use $3$ consecutive windows: `[10, 40]` (sum `50`), `[20, 30]` (sum `50`), and `[50]` (sum `50`). Every window sum is at most $50$, and the window count is $3 \le K$.
* With limit $W = 49$, the file of size `50` cannot fit into any window, so no valid schedule exists.
* With a larger limit such as $W = 150$, all files fit into $1$ window ($\le 3$), whereas $50$ is the minimum valid limit.