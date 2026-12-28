# Release Seeding in a Mirror Network

**Time limit:** 2 seconds  
**Memory limit:** 256 MB

## Context

A backend platform distributes release artefacts (container images and service builds) across $N$ regional registry mirrors. The mirrors are connected by $M$ directed internal replication channels: once a mirror receives a new release, it automatically forwards a copy along all outgoing channels.

Because of network policies, channels are not necessarily symmetric, and for fault tolerance mirrors are often linked into rings and meshes, so the topology contains cycles. Mirrors track the release version and ignore duplicates, so forwarding does not loop infinitely.

Internal replication is free, while a **direct initial upload** (seeding) from central CI storage to mirror $i$ is billed as external egress traffic at cost $c_i$. Before a release, you must choose a minimal set of seed mirrors so that all $N$ mirrors receive the artefact at minimum cost.

A naive rule of seeding only nodes with no incoming channels fails on cycles, greedily picking the cheapest mirrors causes redundant uploads, and computing reachability from every node takes $O(N(N + M))$ time and times out for $N \le 2 \cdot 10^5$.

## Problem Statement

You are given a directed graph of $N$ mirrors ($1$ to $N$) and $M$ directed channels $(u_j, v_j)$. Each mirror $i$ has a direct upload cost $c_i \ge 1$.

When a subset of mirrors $S \subseteq \{1, 2, \dots, N\}$ is seeded, the release reaches every mirror reachable from at least one $s \in S$ via a directed path of length $\ge 0$ (including $S$ itself).

Among all subsets $S$ from which **all** $N$ mirrors are reachable, find:
1. the minimum number of direct uploads $K = |S|$;
2. the minimum total cost

$$C = \sum_{s \in S} c_s.$$

*(Since $c_i \ge 1$, both minima are always achieved on the same subset $S$.)*

Assume that:
- internal replication is free, reliable, and ignores duplicate copies;
- transmission latency and delivery order do not affect the cost;
- the indices of the chosen mirrors do not need to be printed.

## Input Format

The first line contains two integers $N$ and $M$ — the number of mirrors and channels.

The second line contains $N$ integers $c_1, c_2, \dots, c_N$ — direct upload costs.

Each of the next $M$ lines contains two integers $u_j$ and $v_j$ — a directed channel from $u_j$ to $v_j$.

## Output Format

Print two space-separated integers $K$ and $C$ — the minimum number of direct uploads and the minimum total cost.

## Constraints

- $1 \le N \le 2 \cdot 10^5$
- $0 \le M \le 3 \cdot 10^5$
- $1 \le c_i \le 10^9$
- $1 \le u_j, v_j \le N$

Self-loops ($u_j = v_j$) and parallel channels are allowed; the graph need not be connected.

The total cost $C$ can reach $2 \cdot 10^5 \cdot 10^9 = 2 \cdot 10^{14}$ and does not fit into a 32-bit signed integer — use 64-bit integers.

## Examples

### Example 1

**Input**

```text
5 5
50 20 80 10 30
1 2
2 1
2 3
4 5
5 4
```

**Output**

```text
2 30
```

**Explanation**

1. Mirrors $1$ and $2$ are mutually connected ($1 \to 2$ and $2 \to 1$). It is cheaper to seed mirror $2$ for $20$: it forwards the release to mirror $1$ and mirror $3$ (via $2 \to 3$).
2. Mirrors $4$ and $5$ form a separate cycle with no external incoming channels. Choosing the cheaper mirror $4$ for $10$ delivers the release to mirror $5$.
3. Overall, $K = 2$ and $C = 20 + 10 = 30$, even though no vertex has in-degree $0$.

### Example 2

**Input**

```text
4 4
100 5 100 100
1 2
2 3
3 2
4 3
```

**Output**

```text
2 200
```

**Explanation**

1. Mirror $2$ costs only $5$, but cycle $\{2, 3\}$ has no paths to mirrors $1$ and $4$.
2. Neither $1$ nor $4$ has incoming channels, so both must be seeded directly, after which replication reaches $2$ and $3$.
3. The answer is $K = 2$ and $C = 100 + 100 = 200$.
