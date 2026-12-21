# Log Files Merging

A write service saves logs (a record of system events) to disk as separate files of varying sizes. To speed up reading, a background process merges all $N$ files into a single file.

In one step, you can pick any two files of sizes $A$ and $B$ and merge them into a single file of size $A + B$. This takes exactly $A + B$ units of disk load.

If you pick pairs poorly, small chunks get rewritten many times, and for $N$ up to $2 \cdot 10^5$ a slow $O(N^2)$ scan won't fit within the time limit. Find the minimum total disk load needed to merge all files into one.

Assume data is neither compressed nor dropped during merging (the new file size is strictly $A + B$), and ignore header/metadata overhead.

## Input Format
The first line contains an integer $N$ ($1 \le N \le 2 \cdot 10^5$) — the number of files.
The second line contains $N$ space-separated integers $s_1, s_2, \dots, s_N$ ($1 \le s_i \le 10^9$) — the file sizes.

## Output Format
Print a single integer — the minimum total disk load. If there is only one file initially ($N = 1$), print `0`.

## Example
Input:
4
10 20 30 40

Output:
190

Explanation:
1. Merge 10 and 20 -> get 30, cost 30. Remaining files: 30, 30, 40.
2. Merge 30 and 30 -> get 60, cost 60. Remaining files: 60, 40.
3. Merge 60 and 40 -> get 100, cost 100.
Total load: 30 + 60 + 100 = 190.

