# One search for the entire fleet

Which uses less data, one package or three? In the first example, a direct update from build $1$ to build $5$ takes $9000$ bytes. Going through two intermediate builds saves a third of the download.

$$
1 \xrightarrow{2000} 3 \xrightarrow{1000} 2 \xrightarrow{3000} 5
$$

The entire sequence takes $2000+1000+3000=6000$ bytes. Ordinary breadth-first search (BFS) would choose the direct update because it minimizes the number of steps. To account for package sizes, represent each build as a vertex and each package $(u,v,w)$ as a directed edge $u \to v$ of weight $w$. All weights are positive, so we can use Dijkstra's algorithm to find a path of minimum total weight.

## Where should the search start?

We could run a search from each installed build. But if $10^5$ terminals all run different builds and each search scans all $2 \cdot 10^5$ edges, we end up with $2 \cdot 10^{10}$ edge checks.

Notice that **every terminal has the same target**. Let's work backwards. Which builds can reach $T$ in one step? Which builds can reach those builds?

Reverse every edge and keep its weight. In our example, the path becomes

$$
5 \xrightarrow{3000} 2 \xrightarrow{1000} 3 \xrightarrow{2000} 1.
$$

The sum stays the same. We can reverse any path from $s$ to $T$ this way, and reversing it again recovers the original path. The minimum totals must therefore agree. Writing $G$ for the original graph and $G^R$ for the reversed graph, we get

$$
\operatorname{dist}_{G}(s,T)=\operatorname{dist}_{G^R}(T,s).
$$

A single search from $T$ now suffices. Terminals still install packages in the original direction.

## How distances improve

Let $d[v]$ be the smallest download size found so far for an update from build $v$ to the target. Initially, $d[T]=0$ and all other estimates are $\infty$. Insert the pair $(0,T)$ into a min-priority queue.

Extract the pair $(x,v)$ with the smallest distance. If $x \ne d[v]$, we have already found a cheaper path, so skip this stale entry. Otherwise, consider all packages that **lead into** $v$. For each such package $u \to v$ of size $w$, perform the following *relaxation*.

$$
d[u] \gets \min\bigl(d[u],\,w+d[v]\bigr).
$$

If the estimate decreases, insert the new pair $(d[u],u)$ into the queue. Repeat until the queue is empty.

Let's trace the first example with $T=5$.

1. Direct packages to $5$ give us $d[1]=9000$, $d[2]=3000$ and $d[3]=6000$.
2. We pick build $2$ first. Going through it improves $d[3]$ to $1000+3000=4000$ and gives us $d[4]=700+3000=3700$.
3. Build $4$ comes next. No package leads into it, so the estimates stay unchanged.
4. We extract build $3$ with an estimate of $4000$. Now $d[1]=\min(9000,2000+4000)=6000$. We will skip the old entry $(6000,3)$ when it comes out of the queue.

Build $6$ remains unreachable from $5$ in the reversed graph. The catalog contains a package $5 \to 6$, but updating from $6$ requires a path in the opposite direction. For each query, print $d[s_i]$, replacing $\infty$ with $-1$.

## Why is the distance final?

**Dijkstra's invariant.** When we extract a current entry $(x,v)$ from the queue, $x$ already equals the shortest distance to $v$ in the reversed graph.

This holds immediately for $T$. Suppose we reach the first current entry for which a path shorter than $x$ exists. Let $y$ be the first unprocessed vertex on that path. We already processed its predecessor with the correct distance. After relaxation, $d[y]$ cannot exceed the length of the path up to $y$. All weights are positive, so $d[y]<x$. The queue would have returned the entry for $y$ earlier, a contradiction.

Every finite estimate corresponds to an actual path. When the queue is empty, all reachable vertices have been processed. Otherwise, the first unprocessed vertex on a path from $T$ would still have an entry in the queue.

## Time and space

We scan each edge at most once. Including the initial entry, at most $M+1$ entries enter the binary heap. Each query takes $O(1)$ time after the search. The total running time is $O(N+M\log(M+2)+Q)$ and the space requirement is $O(N+M)$. Including the output buffer, the reference solution uses $O(N+M+Q)$ space.

**Why use `long`?** Removing any cycle reduces the total weight. A shortest path therefore contains at most $N-1$ edges. Even when checking one more edge, the sum is at most $N \cdot 10^{10} \le 10^{15}$ bytes. A signed 64-bit integer suffices.