# Cluster Degradation Monitor

A distributed storage cluster consists of $N$ servers and $M$ bidirectional network links. Parallel redundant links may connect the same pair of servers, and the initial network is not required to be connected.

The reliability team simulates cascading failures: at scale $N, M, Q$ up to $200\,000$, recomputing connectivity with `BFS`/`DFS` on each check takes $O(Q(N + M))$ time and causes timeouts, while a standard Disjoint Set Union (DSU) cannot split components when edges are removed.

Implement an analyzer that processes a log of $Q$ events in chronological order. Two servers can communicate if and only if there is a path of active links between them (every server is reachable from itself). Initially, all $M$ links are operational.

Each event has one of two types:
1. `FAIL e` — link $e$ goes down. If it is already down, the event is ignored.
2. `AUDIT` — report three metrics for the current network state:
   - $\text{components}$ — number of connected components;
   - $\text{maxSize}$ — size of the largest connected component;
   - $\text{disconnectedPairs}$ — number of unordered pairs of distinct servers $\{a, b\}$ ($1 \le a < b \le N$) in **different** components.

*(Assumptions: links are bidirectional and never recover; parallel edges and self-loops $u_i = v_i$ are allowed.)*

## Input

First line: three integers $N, M, Q$.
Next $M$ lines: two integers $u_i, v_i$ — endpoints of the $i$-th link (links are numbered $1$ to $M$).
Next $Q$ lines: events `FAIL e` or `AUDIT`.

### Constraints

- $1 \le N \le 200\,000$, $0 \le M \le 200\,000$, $1 \le Q \le 200\,000$
- $1 \le u_i, v_i \le N$, $1 \le e \le M$
- At least one `AUDIT` event is guaranteed in the input.

## Output

For each `AUDIT`, output a single line with three space-separated integers:

$$
\text{components} \quad \text{maxSize} \quad \text{disconnectedPairs}
$$

Since $\text{disconnectedPairs}$ can reach $\frac{N(N-1)}{2} \approx 2 \cdot 10^{10}$, a 64-bit integer type (`long` / `int64`) is required.

## Example

**Input**

```text
6 7 8
1 2
2 3
2 3
3 4
4 5
5 6
4 6
FAIL 2
AUDIT
FAIL 4
AUDIT
FAIL 3
FAIL 3
FAIL 5
AUDIT
```

**Output**

```text
1 6 0
2 3 9
3 3 11
```

### Example Explanation

1. Total pairs: $\binom{6}{2} = 15$. After `FAIL 2`, parallel link `3` keeps $2$ and $3$ connected: first `AUDIT` gives `1 6 0`.
2. `FAIL 4` cuts bridge $(3, 4)$ into $\{1, 2, 3\}$ and $\{4, 5, 6\}$: second `AUDIT` has $3 \cdot 3 = 9$ disconnected pairs (`2 3 9`).
3. First `FAIL 3` splits $\{3\}$ from $\{1, 2\}$, duplicate `FAIL 3` is ignored; `FAIL 5` keeps $\{4, 5, 6\}$ connected. Third `AUDIT` has $\binom{2}{2} + \binom{1}{2} + \binom{3}{2} = 4$ connected pairs and $15 - 4 = 11$ disconnected pairs (`3 3 11`).
