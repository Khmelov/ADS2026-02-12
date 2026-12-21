# Optimal Shipment Batch Size in a Marketplace Logistics Network

A marketplace logistics platform is scheduling a bulk shipment from a central fulfillment center (node $1$) to a regional pick-up point (node $N$). The logistics network consists of $N$ sorting centers and hubs connected by $M$ **directed** linehaul routes (delivery legs).

Each directed route $i$ from node $u_i$ to node $v_i$ is characterized by two parameters:
- available cargo capacity $c_i$ (in standard shipping boxes) — the maximum volume that can be transported on this leg;
- transit duration $l_i$ (in minutes).

To prevent mis-sorting, split-shipment losses, and extra tracking overhead, the routing engine dispatches the goods as a **single indivisible batch** of $B$ boxes along one path from node $1$ to node $N$. Consequently, the capacity of **every** leg along the chosen route must be at least $B$. Furthermore, to meet customer delivery promises, the total transit time summed over all legs in the chosen route must not exceed the SLA deadline of $T_{\max}$ minutes.

As the network scales to hundreds of thousands of hubs and scheduled legs, enumerating all routes causes combinatorial explosion and planner timeouts. Determine the **maximum** integer batch size $B$ that can be delivered from node $1$ to node $N$ in at most $T_{\max}$ minutes.

**Model assumptions:**
- cross-docking and handling times at intermediate hubs are already included in the leg durations $l_i$;
- the batch moves sequentially across consecutive legs without schedule layover penalties at intermediate nodes;
- multiple distinct routes may exist between the same ordered pair of hubs (e.g., operated by different carriers with different capacities and speeds).

## Input Format

The first line contains three integers $N$, $M$, and $T_{\max}$ ($2 \le N \le 10^5$, $0 \le M \le 2 \cdot 10^5$, $0 \le T_{\max} \le 10^{14}$) — the number of logistics nodes, the number of directed routes, and the maximum allowed total delivery time in minutes.

Each of the next $M$ lines contains four integers $u_i, v_i, c_i, l_i$ ($1 \le u_i, v_i \le N$, $1 \le c_i \le 10^9$, $0 \le l_i \le 10^9$) — the origin node, destination node, available route capacity (in boxes), and transit time (in minutes). Parallel directed edges and self-loops ($u_i = v_i$) are permitted.

## Output Format

Print a single integer — the maximum integer batch size $B$ (in boxes) for which there exists a directed path from node $1$ to node $N$ with total transit time $\le T_{\max}$.

If no batch of any size $B \ge 1$ can be delivered from node $1$ to node $N$ within $T_{\max}$ minutes, print `-1`.

## Constraints

- Time limit: $2.0\text{ s}$
- Memory limit: $256\text{ MB}$

## Examples

### Example 1

**Input**
```text
4 5 15
1 2 100 5
2 4 80 12
1 3 60 6
3 4 70 8
2 3 90 2