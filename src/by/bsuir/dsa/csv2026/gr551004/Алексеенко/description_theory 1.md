## Finding a common tempo

Tracks with ranges $[110, 120]$ and $[120, 135]$ share exactly one tempo, $120$ BPM. If we raise the lower bound of the second track to $121$, they can no longer play at the same tempo.

For a run $[l,r]$ we only need two values. The largest lower bound sets the slowest possible tempo, and the smallest upper bound sets the fastest. A common tempo exists exactly when

$$
\max_{l \le i \le r} L_i \le \min_{l \le i \le r} R_i.
$$

## Sliding window

Write the playlist twice in a row. A run starting in the first copy can contain at most $n$ tracks before its first artist repeats. So we only need positions $1$ through $2n-1$.

Add one track at a time on the right. Let $x$ be its artist. The array `last` stores the most recent position of each artist and starts with all zeros. While $last[x] \ge l$ or there is no common tempo, remove one track at a time from the left. Then set $last[x]=r$.

Why can we discard those starts? Adding another track cannot fix a repeated artist or incompatible tempo ranges. Once both conditions hold, we have the longest valid run ending at $r$.

## Two monotonic queues

The first queue stores indices in decreasing order of $L_i$. The second stores them in increasing order of $R_i$. The two bounds we need are always at the front.

Suppose the last index in the first queue has $L_i=115$ and a new track has $L_r=120$. We can remove the old index from the back. The new track has a stricter lower bound and will leave the window later. For upper bounds we reverse the comparison. When a track leaves the window, remove its index from the front of either queue if it is there.

Update the answer only for a strictly longer run. The left end never moves backwards, so ties keep the earliest start. Each index enters each queue once and leaves at most once. Both running time and memory usage are $O(n)$.