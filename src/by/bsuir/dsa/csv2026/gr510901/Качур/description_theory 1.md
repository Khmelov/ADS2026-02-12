When partitioning a sequence of files into at most $K$ windows with per-window limit $W$, it is tempting to look for a direct formula. However, the problem has a clean structural property: if limit $W$ already fits within $K$ windows, then any larger limit $W' > W$ only makes windows roomier and never increases the number of windows needed.

Because of this, the feasibility check $\text{canTransfer}(W, K)$ is **monotone**: small values of $W$ fail (`false`), and from some threshold onward every value succeeds (`true`). Instead of testing limits one by one, we can locate the exact threshold via binary search on the answer.

# Checking a Fixed Window Limit

*Rule of thumb:* for a fixed limit $W$, it is always optimal to greedily pack consecutive files into the current window as long as the running window sum stays within $W$.

If any single file has size strictly greater than $W$ ($a_i > W$), no valid partition exists and we return `false`. Otherwise, a single linear pass produces the minimum number of windows required under limit $W$, and we simply check whether that count is at most $K$.

# Edge Cases and Overflow

In practice, two mistakes happen most often: **32-bit integer overflow** and **degenerate inputs for $N$ or $K$**.

With $N \le 2 \cdot 10^5$ and $a_i \le 10^9$, the total size of all files can reach $2 \cdot 10^{14}$, which overflows a 32-bit `int`. We therefore use `64-bit` (`long`) types and maintain the answer inside the half-open interval $(\text{low}, \text{high}]$ starting with $\text{low} = -1$ and $\text{high} = \sum_{i=1}^{N} a_i$.

For edge cases: when $N = 0$ (and $K \ge 0$), no files need to be sent so the answer is `0`; when $N > 0$ and $K = 0$, no partition is possible so the answer is `-1`.

# Complexity

Each greedy feasibility check runs in $O(N)$ time, and binary search over the range up to $\sum_{i=1}^{N} a_i$ takes $O\left(\log\left(\sum_{i=1}^{N} a_i\right)\right)$ iterations. Total time complexity is $O\left(N \log\left(\sum_{i=1}^{N} a_i\right)\right)$, and space complexity is $O(N)$ to store the file sizes.