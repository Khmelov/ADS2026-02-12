# Configuration Rollout Confirmation

In a distributed cluster of $N$ services, a central coordinator $S$ (the control plane) is responsible for rolling out critical configuration updates (such as revoking compromised keys or toggling routing flags). The services are connected by $M$ unidirectional network links: a link from $u$ to $v$ delivers a message in $w$ milliseconds. Due to asymmetric routing, load-balancer rules, and cross-zone traffic, the latency in one direction may differ from the reverse direction, and a reverse link might not exist at all.

For a new configuration to take effect safely, simply broadcasting it is not enough. At time $t = 0$, the coordinator $S$ already holds the valid configuration and immediately begins sending it along all its outgoing links. For every other service $v \ne S$, the following rules apply:

1. Upon receiving the configuration for the first time at time $t$, service $v$ spends $p_v$ milliseconds validating and applying it locally (schema check, local cache flush). Duplicate copies arriving later are ignored.
2. Once applied at time $t + p_v$, service $v$ immediately:
   - forwards the configuration along all of its outgoing links;
   - emits a lightweight acknowledgment packet (ACK) addressed back to coordinator $S$.
3. ACK packets are routed along directed network links without incurring configuration-application delays at intermediate nodes (transit nodes forward ACKs in $0$ ms; only the link latency $w$ along the path to $S$ counts).

Find the minimum time $T$ (in milliseconds) by which coordinator $S$ has received ACKs from all services $v \ne S$. If at least one service cannot receive the configuration or cannot deliver its ACK back to $S$, output `-1`.

## Input Format

The first line contains three integers $N$, $M$, and $S$ ($1 \le N \le 10^5$, $0 \le M \le 2 \cdot 10^5$, $1 \le S \le N$) — the number of services, the number of directed links, and the coordinator's index.

The second line contains $N$ integers $p_1, p_2, \ldots, p_N$ ($0 \le p_i \le 10^9$) — the local configuration apply time at each service in milliseconds ($p_S$ is provided for format uniformity and is ignored, since $S$ already has the configuration applied at $t = 0$).

Each of the next $M$ lines contains three integers $u_j, v_j, w_j$ ($1 \le u_j, v_j \le N$, $1 \le w_j \le 10^9$), describing a directed link from service $u_j$ to service $v_j$ with latency $w_j$ milliseconds. Parallel links between the same pair of services and self-loops ($u_j = v_j$) are allowed.

## Output Format

Output a single integer — the minimum time $T$ by which every service $v \ne S$ has applied the configuration and delivered its ACK to $S$, or `-1` if full confirmation is impossible.

*(Note: the answer may exceed $2^{31} - 1$; use a 64-bit integer type.)*
