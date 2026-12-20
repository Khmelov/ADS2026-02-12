# Configuration Delivery Over Phased Slots

A cluster of $N$ services (vertices $1 \dots N$) propagates a configuration update across $M$ directed links. Due to power-saving and batching schedules, each directed link $i$ ($1 \le i \le M$) from vertex $u_i$ to vertex $v_i$ can transmit only at integer times $t \ge 0$ satisfying $t \bmod K = r_i$, where $K$ is the schedule period and $r_i$ ($0 \le r_i < K$) is the phase offset of link $i$.

If vertex $u$ is reached at time $t_{\text{avail}}$ (with source $S$ available at $t_{\text{avail}} = 0$), a packet can depart along link $(u, v)$ with phase $r_i$ at the smallest integer $t_{\text{send}} \ge t_{\text{avail}}$ such that $t_{\text{send}} \bmod K = r_i$. Traversal takes $1$ time unit, so the packet arrives at vertex $v$ at time $t_{\text{send}} + 1$ (and $v$ can forward along its outgoing links no earlier than $t_{\text{send}} + 1$).

Find the minimum arrival time at vertex $T$ (using at least one edge). If $T$ cannot be reached, output `-1`.

## Input Format

The first line contains five integers: $N$, $M$, $K$, $S$, and $T$ — the number of vertices, the number of directed edges, the schedule period, the source vertex, and the target vertex.

Each of the next $M$ lines contains three integers $u_i$, $v_i$, and $r_i$ — the start vertex, end vertex, and phase offset of the $i$-th directed edge.

## Output Format

Output a single integer — the minimum arrival time at vertex $T$, or `-1` if $T$ is unreachable.

## Constraints

* $2 \le N \le 5 \cdot 10^4$
* $0 \le M \le 10^5$
* $1 \le K \le 20$
* $1 \le S, T \le N$
* $1 \le u_i, v_i \le N$
* $0 \le r_i < K$
* Use 64-bit integer types for timestamps.

## Example Explanations

Suppose $N = 3$, $M = 2$, $K = 4$, $S = 1$, $T = 3$, starting at time $0$:
* edge $1 \to 2$ with phase $r = 2$: the smallest $t_{\text{send}} \ge 0$ with $t_{\text{send}} \equiv 2 \pmod 4$ is $2$; the packet arrives at vertex $2$ at time $2 + 1 = 3$;
* edge $2 \to 3$ with phase $r = 1$: vertex $2$ is available from time $3$; the smallest $t_{\text{send}} \ge 3$ with $t_{\text{send}} \equiv 1 \pmod 4$ is $5$; the packet arrives at vertex $3$ at time $5 + 1 = 6$.

The answer is `6`.