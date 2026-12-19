# Short Theory

## From battery charge to a maximum subarray sum

Let $b_i$ be the energy balance during hour $i$ and $d_i=-b_i$ its signed deficit. Consider an outage from $l$ through $r$ with battery capacity $C$. Track the gap between a full battery and its current charge. The gap starts at $g_{l-1}=0$. A shortage increases the gap, and a surplus closes it until the battery is full. The amount of missing charge follows

$$
g_i = max(0, g_{i-1}+d_i).
$$

Compute this recurrence even when the gap would exceed $C$. The battery can cover the whole outage exactly when every computed gap is at most $C$. Up to the first step that exceeds $C$, the charge is $C-g_i$. At that step the available charge cannot cover the shortage.

By induction, $g_i$ is the maximum of zero and the deficit sums of subarrays ending at $i$ within the outage. Each such subarray starts at $i$ or extends one ending at $i-1$. So the smallest feasible capacity is the maximum subarray sum in $d_l,dots,d_r$, with an empty subarray of sum zero allowed.

## Segment tree

For each segment, store its total sum $S$, maximum prefix sum $P$, maximum suffix sum $T$, and maximum subarray sum $M$. The last three quantities allow an empty subarray. A leaf of value $d$ has $S=d$ and $P=T=M=max(0,d)$.

For adjacent left and right child segments $L$ and $R$, merge them in that order.

$$
\begin{aligned}
S &= S_L+S_R, \\
P &= \max(P_L,S_L+P_R), \\
T &= \max(T_R,S_R+T_L), \\
M &= \max(M_L,M_R,T_L+P_R).
\end{aligned}
$$

A best subarray can lie in either child or cross the boundary. In the crossing case, it is a suffix of the left child followed by a prefix of the right child. The prefix and suffix formulas follow by considering whether they extend into the other child.

Build the tree in $O(n)$ time. For an update, replace the leaf and recompute its ancestors. For a query, merge the segment summaries in left-to-right order and return $M$. Each operation takes $O(\log(n+1))$ time. The tree uses $O(n)$ memory. Use Java `long` for all four quantities.
