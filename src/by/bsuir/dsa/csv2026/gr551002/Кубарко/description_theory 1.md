# Solution Outline

For each pair of prefixes $(i,j)$, store two earliest finish times, one for each roll. Both prefixes are empty at time $0$ with the initial roll loaded. All other states start out unreachable.

Take the next job from the front of either remaining queue. If the roll matches, start printing immediately. Otherwise, find the first available changeover after time $t$. Discard windows shorter than $S$ and use binary search to find the first interval with $R_j-S\ge t$. The change ends at $\max(t,L_j)+S$. Add the print duration and keep the transition if it meets the deadline.

Between print jobs with different rolls, it is enough to keep the last change from a feasible schedule and wait instead of making the others. When the rolls match, wait instead of making any intervening changes. For the same prefixes and roll, an earlier state can wait and repeat a later schedule. Thus two earliest times suffice. Take the smaller time after printing both queues, or `-1` if both states are unreachable.

Time is $O(K+(N+1)(M+1)\log(K+2))$ and space is $O(N+M+K+1)$ with one row of states. Store times in 64-bit integers.
