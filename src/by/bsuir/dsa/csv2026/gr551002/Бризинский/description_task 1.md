# Datacenter Backbone Network Optimization

An infrastructure team is connecting $N$ geographically distributed datacenters (numbered from $1$ to $N$) into a unified distributed database cluster. To support consensus protocols and prevent split-brain scenarios, all $N$ datacenters must form a single connected network.

Part of the backbone is already deployed: there are $E$ existing bidirectional fiber links between some pairs of datacenters. These links are already paid for (zero incremental cost) and pre-certified for latency.

To connect the remaining segments, telecom providers submitted $M$ commercial offers for new bidirectional leased links. Offer $i$ is given by a tuple $(u_i, v_i, w_i, l_i)$:
- $u_i, v_i$ — endpoints of the proposed link;
- $w_i$ — monthly lease cost;
- $l_i$ — guaranteed round-trip latency (RTT) in milliseconds.

Synchronous replication enforces a strict SLA threshold: every **newly leased** link must satisfy $l_i \le L_{\max}$. Offers with $l_i > L_{\max}$ cannot be used. With up to $2 \cdot 10^5$ nodes and $3 \cdot 10^5$ offers, $O(N^2)$ spanning-tree algorithms exceed time and memory limits.

**Model assumptions:**
- all links (existing and proposed) are bidirectional;
- both existing links and offers may include parallel links between the same pair of datacenters, cycles, and diagnostic self-loops ($u = v$);
- the $E$ existing links are already active, cannot be removed, and are exempt from the $L_{\max}$ check;
- every proposed link has strictly positive cost $w_i \ge 1$.

Determine:
1. The minimum total monthly cost $W_{\min}$ of newly leased links (satisfying $l_i \le L_{\max}$) required to connect all $N$ datacenters into a single connected component.
2. The number of newly leased links $K$ in this optimal configuration.

If it is impossible to connect all $N$ datacenters while respecting $L_{\max}$, output `-1`.

## Input Format

The first line contains four integers $N$, $E$, $M$, $L_{\max}$ ($1 \le N \le 2 \cdot 10^5$, $0 \le E \le 2 \cdot 10^5$, $0 \le M \le 3 \cdot 10^5$, $0 \le L_{\max} \le 10^9$).

Each of the next $E$ lines contains two integers $a_j, b_j$ ($1 \le a_j, b_j \le N$) representing an existing link.

Each of the next $M$ lines contains four integers $u_i, v_i, w_i, l_i$ ($1 \le u_i, v_i \le N$, $1 \le w_i \le 10^9$, $0 \le l_i \le 10^9$) representing a commercial offer.

## Output Format

If a connected network can be formed, print two space-separated integers: $W_{\min}$ and $K$. If the cluster is already connected without leasing any new links, print `0 0`.

Otherwise, print `-1`.

## Constraints

- Time limit: $2\text{ s}$
- Memory limit: $256\text{ MB}$
- $1 \le N \le 2 \cdot 10^5$, $0 \le E \le 2 \cdot 10^5$, $0 \le M \le 3 \cdot 10^5$
- $1 \le w_i \le 10^9$, $0 \le l_i, L_{\max} \le 10^9$ (64-bit signed integers are required for $W_{\min}$)

## Examples

### Example 1

**Input:**
```text
5 2 6 10
1 2
3 4
2 3 100 15
2 3 250 8
1 4 200 10
4 5 150 5
2 5 180 9
1 2 50 3