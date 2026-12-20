# Dedicated Inter-DC Backbone

A cloud provider operates $N$ data centers numbered from $1$ to $N$. To exchange traffic across the infrastructure, engineering must build a single connected backbone network so that every data center can reach every other data center directly or via intermediate links.

The infrastructure team has a list of $M$ candidate point-to-point links (leased dark fiber or dedicated circuits). Each candidate link $i$ connects data centers $u_i$ and $v_i$ and has an annual lease and maintenance cost $w_i$. There may be multiple candidate links between the same pair of data centers from different providers (parallel edges), as well as self-loops ($u_i = v_i$).

As the number of sites grows up to $2 \cdot 10^5$ and candidate links up to $5 \cdot 10^5$, enumerating subsets or re-scanning the graph for each candidate link causes timeouts. Find the minimum total annual cost of links that form a connected backbone across all $N$ data centers, or determine that no such connected network can be formed.

## Input Format

The first line contains two integers $N$ and $M$ ($1 \le N \le 2 \cdot 10^5$, $0 \le M \le 5 \cdot 10^5$) — the number of data centers and the number of candidate links.

Each of the next $M$ lines contains three integers $u_i$, $v_i$, $w_i$ ($1 \le u_i, v_i \le N$, $1 \le w_i \le 10^9$) — the endpoints and annual cost of the $i$-th candidate link.

## Output Format

Output a single integer — the minimum total annual cost of links connecting all $N$ data centers into a single connected network.

If it is impossible to connect all data centers into a single connected network, output `-1`.

## Constraints

* $1 \le N \le 2 \cdot 10^5$
* $0 \le M \le 5 \cdot 10^5$
* $1 \le u_i, v_i \le N$
* $1 \le w_i \le 10^9$
* Time limit: $1.5$ s.
* Memory limit: $256$ MB.

## Example Explanations

In the first example, there are $4$ data centers and $5$ candidate links. Selecting links $(1, 3)$ with cost $1$, $(2, 3)$ with cost $2$, and $(3, 4)$ with cost $3$ connects all data centers with total cost $1 + 2 + 3 = 6$. No connected subset of links has a smaller total cost.