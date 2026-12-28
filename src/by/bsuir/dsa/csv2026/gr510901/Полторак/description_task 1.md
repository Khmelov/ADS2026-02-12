# Protocol Encapsulation Routing

A cloud provider's distributed infrastructure consists of $N$ routing nodes (proxy servers) and $M$ directed network links between them. The network topology is divided into two transport planes:
* **type `0`** — internal high-speed datacenter fabric (unencrypted frame forwarding);
* **type `1`** — external secure inter-datacenter plane (cryptographically encapsulated tunneling).

Transmitting a packet along the $i$-th directed link from node $u_i$ to node $v_i$ takes $w_i$ microseconds. However, if a packet arrives at an intermediate node via a link of one transport type and leaves via a link of the **other** type, the router must perform header re-encapsulation (encryption or decryption), adding a fixed overhead penalty of $P$ microseconds.

The engineering team is building a routing service for critical telemetry traffic. During peak loads, central hub routers handle hundreds of thousands of routes: naive path enumeration or explicitly constructing an edge-to-edge line graph (where adjacent link pairs become vertices) causes a quadratic $\Theta(M^2)$ explosion in transitions, exhausting memory and violating route-computation SLAs.

Find the minimum total latency required to deliver a packet from the source node $S$ to the destination node $T$.

**Model Assumptions:**
1. At the source node $S$, the packet is generated locally at the application layer, so taking the **first** outgoing link incurs no conversion penalty $P$ regardless of its transport type.
2. At the destination node $T$, the packet is consumed directly from the incoming link without further re-encapsulation.
3. If $S = T$, the packet is already at the destination and the delivery time is $0$.
4. Parallel links between the same pair of nodes (including links of different transport types) and self-loops ($u_i = v_i$) are allowed.

## Input Format

The first line contains five integers $N$, $M$, $S$, $T$, and $P$ — the number of nodes, the number of directed links, the source node index, the destination node index, and the transport-switching penalty, respectively.

Each of the next $M$ lines describes a link and contains four integers $u_i$, $v_i$, $w_i$, and $t_i$:
* $u_i, v_i$ — the start and end nodes of the link;
* $w_i$ — the base transmission latency of the link in microseconds;
* $t_i \in \{0, 1\}$ — the transport plane type of the link.

## Output Format

Print a single integer — the minimum packet delivery latency from node $S$ to node $T$ in microseconds. If $T$ is unreachable from $S$, print `-1`.

## Constraints

* $1 \le N \le 10^5$
* $0 \le M \le 2 \cdot 10^5$
* $1 \le S, T \le N$
* $0 \le P \le 10^9$
* $1 \le u_i, v_i \le N$
* $1 \le w_i \le 10^9$
* $t_i \in \{0, 1\}$