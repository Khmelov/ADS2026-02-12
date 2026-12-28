# LRU and Optimal Cache Misses

*Brief theory.*

**Idea.** LRU maintains the recency order and evicts the oldest key. OPT knows the whole log in advance, so it evicts the key whose next use is farthest away; this gives a lower bound on misses against which LRU is compared.

## Model and invariants

A cache of capacity $C$ processes the log $a_1,\dots,a_N$; $S_t$ is the content after step $t$, with $S_0=\varnothing$. A miss is $a_t\notin S_{t-1}$; on a miss with $|S_{t-1}|=C$ one victim is evicted, then $a_t$ is inserted. We need the counters $M_{\mathrm{LRU}}$ and $M_{\mathrm{OPT}}$.

**LRU.** Keys are kept in order of recency: the head is the most recent key, the tail is the oldest. Invariant: after every step the list order equals the order of the last requests to the keys, from most to least recent. Hence the tail is exactly $\arg\min\mathrm{last}$, i.e. the correct victim. A hit moves the key to the head; a miss inserts the new key at the head and, on overflow, removes the tail; the invariant is preserved.

**OPT (Belady).** The priority of a cached key $k$ is the position of its nearest future request $\mathrm{next}(k)$; if there is no such request, the priority is $+\infty$. Invariant: `curNext[k]` equals the current $\mathrm{next}$ for every cached key; the heap may still contain stale entries, which are ignored and removed lazily. Hence the valid top of the heap is exactly the key with the farthest next use. On a hit at position $i$ the old priority of the key is exactly $i$ (that was its nearest position) and the new one is $\mathrm{nxt}[i]$; the invariant is preserved at every step.

If several keys have priority $+\infty$, none of them occurs in the log again. Evicting any of them causes no additional misses, so the choice does not affect the counter and no tie-break is needed.

## Efficient algorithms

**LRU — hash table + doubly linked list.** The hash table stores, for each key, a pointer to its node; the list defines the recency order. A hit unlinks the node and moves it to the head. A miss on overflow removes the tail, then a new node is inserted at the head. Each request costs $O(1)$ expected; memory is $O(\min(C,D))$, where $D$ is the number of distinct keys.

**OPT — precomputed $\mathrm{next}$ + max-heap with lazy deletion.** A right-to-left pass computes $\mathrm{nxt}[i]$ — the next position $j>i$ with $a_j=a_i$, or a sentinel larger than $N$ ($N+1$ with 1-based positions, $N$ with 0-based positions; "infinitely far"). Then a left-to-right pass runs: the cache is a set of keys, and `curNext[k]` is the current priority of key $k$. On a hit at position $i$, set `curNext[a_i] = nxt[i]` and push the pair $(\mathrm{nxt}[i], a_i)$ into the heap. On a miss: if the cache is full, the victim is taken from the top of the heap while discarding stale entries (the key is no longer cached, or its priority differs from `curNext`); then $a_i$ is inserted into the cache, `curNext[a_i] = nxt[i]`, and the pair $(\mathrm{nxt}[i], a_i)$ is pushed into the heap. Each position creates at most one entry and each entry is removed at most once, so the total cost is $O(N\log N)$ time and $O(N)$ memory.

An equivalent alternative for OPT is an ordered set of finite priorities plus a separate collection of $+\infty$ keys. It is **not mandatory**: a heap with lazy deletion gives the same asymptotics and is simpler to implement.

## Correctness

- **LRU.** The list-order invariant guarantees that on overflow the key with the earliest last request is removed, so the simulation follows LRU exactly.
- **OPT.** The priority invariant guarantees that every victim is the key with the farthest future request, so the simulation follows Belady's rule exactly.
- **Belady's optimality (exchange sketch).** Consider the first step at which policies $A$ and $B$ are in the same cache state but choose different victims: $B$ evicts $x$, while $A$ evicts $y\ne x$. By $B$'s rule, the next request to $x$ is no earlier than the next request to $y$. Modify $A$: at this step it evicts $x$ instead of $y$ and keeps $y$ in the cache. After the swap the modified $A$ coincides with $B$; until the next request to $y$, key $x$ is not requested, so no extra misses appear, and at the request to $y$ the modified $A$ gets a hit where the original $A$ had a miss. The exchange can be repeated from the next divergence until the policies coincide. Hence any policy can be transformed into $B$ without increasing the number of misses; no policy produces fewer misses than OPT, and $M_{\mathrm{OPT}}$ is an achievable lower bound.

## Why the naive simulation is too slow

A naive implementation keeps the cache in an array and scans it linearly for the victim on every miss: $O(C)$ per request, $O(NC)$ in total. With $N=2\cdot10^5$ and $C=10^5$ this is about $2\cdot10^{10}$ operations — a timeout; memory proportional to $C$ is also unacceptable when $C=10^9$. The efficient versions replace the linear scan with $O(1)$ list operations (LRU) and $O(\log N)$ heap operations (OPT), storing only the keys actually cached. If $C\ge D$, where $D$ is the number of distinct keys, both policies produce exactly $D$ misses; this observation allows avoiding memory proportional to $C$ and handling $C=10^9$ correctly.

## Final complexity

Time $O(N\log N)$, memory $O(N)$ (more precisely $O(N+\min(C,D))$). Both counters do not exceed $N$.
