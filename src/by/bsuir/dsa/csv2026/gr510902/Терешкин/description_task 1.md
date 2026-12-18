# LRU and Optimal Cache Misses

## Context

An edge cache (an API proxy or CDN node) serves requests for resources identified by integer keys. The requests of a period are recorded in a log; the cache has fixed capacity $C$ and holds at most $C$ distinct keys.

An engineer needs to know how many misses a chosen eviction policy produces and how far it is from the theoretical minimum. Two policies are considered:

- **LRU** (least recently used) evicts, on overflow, the key that has not been requested for the longest time. It can be deployed, because it decides using the past only.
- **OPT** is the optimal offline policy (Belady's policy): on overflow it evicts the key whose next request is the latest. It knows the whole log in advance, so it serves as a **benchmark and a lower bound**: no policy can produce fewer misses on this log. It is not a policy to deploy in a running service — in real time future requests are unknown; OPT exists only as a comparison baseline.

Given the log, compute the numbers of misses $M_{\mathrm{LRU}}$ and $M_{\mathrm{OPT}}$.

## Formal model

The log is a sequence of integers $a_1,\dots,a_N$. After step $t$ the cache is a set $S_t$ of keys, $|S_t|\le C$; the initial state is $S_0=\varnothing$.

At step $t$:

- if $a_t\in S_{t-1}$, this is a **hit**;
- otherwise this is a **miss**; if in addition $|S_{t-1}|=C$, exactly one key (the victim) is removed from the cache and then $a_t$ is inserted; if $|S_{t-1}|<C$, the insertion happens without eviction.

$$M=\#\{\,t\in[1,N]: a_t\notin S_{t-1}\,\}.$$

To choose the victim, let
$$\mathrm{last}_t(k)=\max\{j<t: a_j=k\},\qquad
\mathrm{next}_t(k)=\min\{j>t: a_j=k\}$$
(if no such $j$ exists, $\mathrm{next}_t(k)=+\infty$).

- LRU evicts $e=\arg\min_{k\in S_{t-1}}\mathrm{last}_t(k)$.
- OPT evicts $e=\arg\max_{k\in S_{t-1}}\mathrm{next}_t(k)$; a key that is never requested again has $\mathrm{next}_t(k)=+\infty$ and counts as the farthest.

Both policies are simulated independently, each on the same log.

## Rules

1. Both policies start with an empty cache.
2. A request for a cached key is a hit; it refreshes recency (LRU) and the next-use priority (OPT).
3. A miss while the cache is not full is a miss without eviction.
4. On a miss with a full cache, exactly one key is evicted and then the requested key is inserted.
5. LRU evicts the key that has not been requested for the longest time.
6. OPT evicts the key whose next request is the latest; if a key has no future request, it counts as the farthest.
7. If several cached keys are never requested again, evicting any of them yields the same number of misses; a separate tie-break rule is not needed.
8. Only the counts are output; no percentages or rounding are used.

## Input

The first line contains two integers $N$ and $C$ — the length of the log and the cache capacity.

The second line contains $N$ integers $a_1,\dots,a_N$ — the identifiers of the requested resources.

Constraints:

- $1\le N\le 2\cdot10^5$;
- $1\le C\le 10^9$;
- $1\le a_i\le 10^9$;
- time limit: 2 seconds;
- memory limit: 256 MB.

The solution uses standard input and standard output; the programming language is not fixed.

$C$ may exceed the number of distinct keys in the log; $C$ must be read as a 64-bit integer, and memory proportional to $C$ must not be allocated.

## Output

One line with two integers $M_{\mathrm{LRU}}$ and $M_{\mathrm{OPT}}$, separated by a single space.

## Example

Input:

```
6 2
1 2 3 1 2 3
```

Output:

```
6 4
```

Explanation. LRU misses on all six requests: after `1 2`, request `3` evicts `1`, request `1` evicts `2`, request `2` evicts `3`, and the final `3` misses again, so $M_{\mathrm{LRU}}=6$. OPT evicts `2` on the third request (the next request to `1` comes earlier) and `1` on the fifth (it never appears again), so the requests at positions 4 and 6 hit the cache: $M_{\mathrm{OPT}}=4$.
