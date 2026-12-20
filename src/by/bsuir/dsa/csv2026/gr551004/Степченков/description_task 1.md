# Directory Tree Disk Quota Monitoring

## Context and Problem Statement

In a distributed file storage system (NAS), data is organized as a rooted tree of $N$ directories numbered from $1$ to $N$. The root directory is always numbered $1$. For each directory $i$, an initial value $s_i$ is given — the total size of files (in bytes) stored **directly** inside directory $i$ (excluding nested subdirectories).

The system receives a stream of $Q$ events of two types:
1. **File size update $1\ u\ \Delta$:** files are created, appended, or deleted directly inside directory $u$, changing its direct file size by $\Delta$ bytes ($\Delta$ may be negative, but it is guaranteed that the direct file size of directory $u$ never becomes negative).
2. **Disk quota query $2 $u :** the monitoring service requests the total size of all files in the subtree of directory $u$ (including directory $u$ itself and all nested subdirectories at any depth).

When $N$ and $Q$ scale up to $2 \cdot 10^5$, both naive approaches fail to meet the time limit:
- traversing the subtree on every type `2` query degrades to $O(N \cdot Q)$ (e.g., on a star topology or repeated root queries);
- propagating updates up to the root on every type `1` query also degrades to $O(N \cdot Q)$ on a deep chain of directories.

Implement an algorithm that processes all $Q$ events in $O((N + Q) \log N)$ time and $O(N)$ memory.

> **Assumptions:** the directory hierarchy is static (directories are neither moved nor deleted during event processing); filesystem metadata overhead is ignored.

## Input Format

- The first line contains two integers $N$ and $Q$ ($1 \le N \le 2 \cdot 10^5$, $1 \le Q \le 2 \cdot 10^5$) — the number of directories and the number of events.
- The second line contains $N$ integers $s_1, s_2, \dots, s_N$ ($0 \le s_i \le 10^9$) — the initial direct file sizes of each directory.
- The next $N - 1$ lines describe the tree structure: each line contains two integers $p_i, c_i$ ($1 \le p_i, c_i \le N$, $p_i \ne c_i$), indicating that directory $p_i$ is the direct parent of directory $c_i$. It is guaranteed that the edges form a valid rooted tree with root $1$.
- The next $Q$ lines describe the events in one of two formats:
  - `$1\ u\ \Delta$ ($1 \le u \le N$, $-10^9 \le \Delta \le 10^9$);
  - $2 $u ($1 \le u \le N$).

## Output Format

For each type `2` event, print a single integer on a new line — the current total size of files in the subtree of directory $u$. If there are no type `2` events in the input, output nothing.

> **Note:** the total size of files in a subtree may exceed $2^{31} - 1$, so use a 64-bit integer type (`long` in Java / `int64_t` in C++).

## Example

**Input:**
```text
5 4
10 20 30 40 50
1 2
1 3
2 4
2 5
2 1
1 4 -15
2 2
2 1
```

**Output:**
```text
150
95
135
```

**Explanation:**
1. Initially, the subtree of directory `1` contains all 5 directories: $10 + 20 + 30 + 40 + 50 = 150$.
2. Event `1 4 -15` decreases the direct file size of directory `4` from $40$ to $25$.
3. The subtree of directory `2` consists of directories `2`, `4`, and `5`: $20 + 25 + 50 = 95$.
4. The subtree of directory `1` now has a total size of $150 - 15 = 135$.