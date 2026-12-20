**Idea and Monotonicity:** If the ring can be partitioned into $\le K$ partitions with load $\le X$, it can also be partitioned with any $X' > X$. Thus, we apply **Binary Search on the Answer** on $[H + \max A_i, H + \sum A_i]$. For a given $X$, the segment-sum limit is $L = X - H$. If $L < \max A_i$, it is impossible.

**Correctness of the Greedy Cut (Exchange Argument):**
For a fixed $X$ and start segment $s$, the greedy algorithm includes segments until the sum exceeds $L$. By induction on the partition index, the greedy end of the $j$-th partition is no less than the end of the $j$-th partition in any other valid cut. Hence, the greedy pass minimizes the number of partitions required.

**From $\le K$ to exactly $K$:** Since $K \le N$ and $A_i > 0$, if we cover the ring with $m \le K$ partitions, we can split them into exactly $K$ non-empty parts. The load of any new part $H + \text{sum} \le H + \text{sum}_{old} \le X$, so the peak load does not increase.

**Circular Specifics and Binary Lifting:** A ring has no fixed start. We need to check if there exists a start $s \in [0, N-1]$ such that $K$ greedy steps cover $N$ segments. We compute $next[i]$ (furthest index reachable from $i$) using two pointers in $O(N)$. Then we build a binary lifting table in $O(N \log K)$ and check in $O(\log K)$ per start that $K$ jumps reach position $\ge s + N$.

**Complexity:** $O(N \log K \log(\sum A_i))$ time and $O(N \log K)$ auxiliary space.