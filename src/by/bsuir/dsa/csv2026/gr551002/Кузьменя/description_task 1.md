# Network Routing During Server Outages

A corporate network consists of $N$ servers (numbered $1$ to $N$) and $M$ bidirectional communication links. Each link counts as one hop; parallel links and self-loops are allowed.

A monitoring agent on server $S$ sends diagnostic packets across the network. During an outage, $K$ servers are offline: an offline server **can neither send, receive, nor forward** packets.

For each of $Q$ target servers $t_1, \dots, t_Q$, find the minimum number of hops from $S$ to $t_i$ avoiding offline servers, or output `-1` if delivery is impossible (including when $t_i$ or $S$ itself is offline).

## Input Format

- Line 1: three integers $N, M, S$ — number of servers, links, and source server ID.
- Next $M$ lines: two integers $u_i\ v_i$ — endpoints of the $i$-th bidirectional link.
- Next line: integer $K$, followed (if $K > 0$) by $K$ distinct offline server IDs $f_1, \dots, f_K$.
- Last line: integer $Q$, followed by $Q$ target server IDs $t_1, \dots, t_Q$ (may repeat).

## Output Format

Print $Q$ space-separated integers on one line — the minimum hop count to each $t_i$ in query order, or `-1`.

## Constraints

- $1 \le N \le 10^5$, $0 \le M \le 2 \cdot 10^5$, $1 \le S \le N$
- $0 \le K \le N$, $1 \le Q \le 10^5$, $1 \le u_i, v_i, f_j, t_r \le N$
- Expected complexity: $O(N + M + Q)$

## Examples

### Example 1
**Input:**
```text
6 7 1
1 2
2 6
2 3
3 6
1 4
4 5
5 6
1 2
5 1 2 3 5 6
```
**Output:**
```text
0 -1 4 2 3
```
*Explanation:* server `2` is offline, forcing the detour `1 -> 4 -> 5 -> 6 -> 3`.

### Example 2
**Input:**
```text
6 5 1
1 2
2 3
3 5
1 4
4 5
0
4 2 3 5 6
```
**Output:**
```text
1 2 2 -1
```
*Explanation:* with $K = 0$, the shorter path `1 -> 4 -> 5` (length `2`) is chosen; server `6` is isolated (`-1`).