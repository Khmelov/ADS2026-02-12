# Cluster Connectivity Degradation

A cluster consists of $N$ servers numbered from $1$ to $N$. Server $i$ runs $w_i$ service instances (if $w_i = 0$, the server acts only as a transit router). There are $M$ bidirectional network links between servers, numbered from $1$ to $M$.

Network health is measured by the cross-server connectivity metric — the number of unordered pairs of service instances on distinct servers connected by a path of active links. For the current graph of active links $G$, it is defined as:

$$C(G) = \sum_{\substack{1 \le u < v \le N \\ u \sim_G v}} w_u \cdot w_v$$

where $u \sim_G v$ means there is a path between nodes $u$ and $v$ in $G$ (possibly passing through transit nodes with $w_i = 0$).

During an outage, a sequence of $Q$ link failures $e_1, e_2, \dots, e_Q$ is logged. Once a link fails, it is never restored. Compute the value of $C(G)$ after each of the $Q$ failures.

Recomputing connected components from scratch with BFS or DFS after every event takes $O(Q(N + M))$ time and times out when $N, M, Q \sim 2 \cdot 10^5$. Design an algorithm that processes the entire log in nearly linear time.

### Notes

- All links are bidirectional, and there are no self-loops ($u_j \neq v_j$).
- Multiple redundant links may exist between the same pair of servers: breaking one does not disconnect them as long as another path remains active.
- The failed link indices $e_1, \dots, e_Q$ are pairwise distinct.
- The initial graph may be disconnected.

### Input Format

- First line: three integers $N$, $M$, $Q$ — the number of servers, links, and failures.
- Second line: $N$ integers $w_1, w_2, \dots, w_N$ — the number of service instances on each server.
- Next $M$ lines: link descriptions; the $j$-th line ($1 \le j \le M$) contains two integers $u_j$ and $v_j$ — the indices of the connected servers.
- Last line: $Q$ distinct integers $e_1, e_2, \dots, e_Q$ — the link indices in the order they failed.

### Constraints

- $2 \le N \le 2 \cdot 10^5$
- $1 \le M \le 2 \cdot 10^5$
- $1 \le Q \le M$
- $0 \le w_i \le 10^4$ for all $1 \le i \le N$
- $1 \le u_j, v_j \le N$, $u_j \neq v_j$ for all $1 \le j \le M$
- $1 \le e_k \le M$ for all $1 \le k \le Q$, all $e_k$ are pairwise distinct

### Output Format

Print $Q$ lines: the $k$-th line ($1 \le k \le Q$) must contain a single integer — the value of $C(G)$ immediately after link $e_k$ fails. The answer may exceed $2^{31} - 1$, so use a 64-bit integer type (`long` / `int64_t`).

### Sample

Input:
```text
5 5 4
10 20 30 40 50
1 2
2 3
1 3
3 4
4 5
3 4 1 2
```

Output:
```text
8500
3100
2600
2000
```

### Explanation

1. Link $3$ `(1, 3)` fails: all $5$ servers stay connected via the path $1 - 2 - 3 - 4 - 5$, so the sum of pairwise weight products is $8500$.
2. Link $4$ `(3, 4)` fails: the cluster splits into $\{1, 2, 3\}$ ($10\cdot 20 + 10\cdot 30 + 20\cdot 30 = 1100$) and $\{4, 5\}$ ($40\cdot 50 = 2000$), giving $3100$.
3. Link $1$ `(1, 2)` fails: node $1$ becomes isolated, leaving $\{1\}$, $\{2, 3\}$ ($600$), and $\{4, 5\}$ ($2000$), giving $2600$.
4. Link $2$ `(2, 3)` fails: only link $5$ `(4, 5)` remains active, giving $2000$.