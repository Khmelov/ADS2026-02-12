## Balancing Neural Network Layers Across GPUs

Pipeline training has one annoying catch: every GPU ends up waiting for the slowest one. You can buy eight graphics cards, split the layers badly, and end up barely faster than with a single card. So the goal is to distribute the layers in a way that keeps the longest stage as short as possible.

Trying every split is hopeless: there are $\binom{N-1}{K-1}$ ways to cut $N$ layers into $K$ stages. A DP $dp[j][i]$ over the number of stages and the prefix length runs in $O(N^2 K)$, which is still far too slow for $N = 2 \cdot 10^5$. So how can we do better?

## Binary Search on the Answer

Let's ask an easier question first: can we fit within time $T$? We call $T$ *feasible* if the layers can be split into at most $K$ contiguous stages such that every stage $[l, r]$ satisfies

$$
\sum_{i=l}^{r} t_i \le T, \qquad \sum_{i=l}^{r} m_i \le M
$$

What we need is the smallest feasible $T$.

Notice that if $T$ is feasible, then so is any $T' > T$, since the very same split still works. This means all the infeasible values come first, and from some point on every value is feasible. Binary search is exactly the tool for finding that point.

## The Greedy Check

*Rule of thumb:* keep adding layers to the current stage while it fits both the time limit and the memory limit. As soon as the next layer doesn't fit, start a new stage with it.

If some layer doesn't fit even into an empty stage ($t_i > T$ or $m_i > M$), then $T$ is infeasible. Otherwise, all that's left is to count the stages and compare that number with $K$.

Why can't the greedy approach lose?

> The greedy algorithm never uses more stages than any other valid split.

**Proof.** Let $g_j$ be the end of the $j$-th greedy stage, and $p_j$ the end of the $j$-th stage in some other valid split. We show by induction that $g_j \ge p_j$, which means the greedy algorithm never falls behind.

For $j = 1$ this is obvious: the greedy algorithm takes the longest valid prefix.

Now suppose $g_{j-1} \ge p_{j-1}$. If $g_{j-1} \ge p_j$, there is nothing to prove. Otherwise, the segment $[g_{j-1}+1, p_j]$ lies inside the stage $[p_{j-1}+1, p_j]$. That stage fit both limits, so any part of it fits too, and the greedy algorithm gets at least as far as $p_j$.

One subtlety remains: the greedy algorithm may use fewer than $K$ stages. That's fine:

* The problem doesn't require us to use every GPU.
* Even if exactly $K$ stages were required, we could cut any stage with several layers in two. Neither time nor memory would increase, and we won't run out of layers because $K \le N$.

## When There Is No Answer

The memory limit doesn't depend on $T$ at all, and the loosest possible time limit is

$$
T = S = \sum_{i=1}^{N} t_i
$$

So if even $S$ is infeasible (some layer is larger than $M$, or memory alone forces more than $K$ stages), no value of $T$ will help, and we print `-1`.

## Search Bounds

We only need to search the range $[\max t_i, S]$:

* The answer can't be smaller than $\max t_i$, because the slowest layer has to go into some stage.
* It can't be larger than $S$ either, which is the time needed to run all layers on one GPU.

Keep in mind that the sums reach $2 \cdot 10^{14}$ and $M$ goes up to $10^{15}$, so everything has to be stored in `long long`.

## Complexity

A single check is one pass over the array, which takes $O(N)$. The binary search performs $O(\log S)$ checks, or about $48$. That gives $O(N \log S)$ time in total and $O(N)$ memory to store the input.
