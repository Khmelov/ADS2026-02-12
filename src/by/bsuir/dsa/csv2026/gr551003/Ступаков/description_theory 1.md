**Model.** Let $c(x)$ be the number of accepted bookings occupying minute $x$. A booking $[l, r]$ occupies $[l, r+4]$ and is accepted if $\max_{x \in [l, r+4]} c(x) < K$. We need "add on a segment" and "maximum on a segment", so we use a segment tree with lazy values.

**Invariant.** $0 \le c(x) \le K$ for all $x$.

**Machine assignment.** Sessions start in increasing order of $l$, and sessions on one machine do not overlap. So it is enough to check the last session on each machine. If no machine is free, then $K$ bookings already occupy minute $l$, which contradicts the invariant.

**Complexity.** Accept or cancel: $O(\log T)$, where $T = 1440$. Start a session: $O(\log Q)$. Total $O(Q \log Q)$, memory $O(T + Q)$.