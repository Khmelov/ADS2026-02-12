# Single Points of Failure in a Service Topology

Before a major release, an SRE team audits the fault tolerance of an internal network. The network consists of $n$ services numbered from $1$ to $n$ and $m$ bidirectional network links. Service $1$ is the entry gateway, service $n$ is the database. Every request travels from the gateway to the database through a chain of links.

You need to find the links that have **no backup**: if only this single link fails (and all other links work), the database can no longer be reached from the gateway. Such links must be duplicated before the release.

Checking each link separately ("remove it and run a traversal") is too slow: for $n = 2 \cdot 10^5$ and $m = 4 \cdot 10^5$ it takes about $10^{11}$ operations. A near-linear solution is required.

## Input Format

The first line contains two integers $n$ and $m$ — the number of services and the number of links.

Each of the next $m$ lines contains two integers $u_i$ and $v_i$ — link number $i$ (numbered from $1$ in input order) connects services $u_i$ and $v_i$ in both directions.

It is guaranteed that $u_i \ne v_i$ (no self-loops) and that the network is connected: every service can reach every other service. There may be several links between the same pair of services; each of them is a separate link and fails independently of the others.

## Output Format

On the first line, print $k$ — the number of links whose individual failure makes service $1$ unreachable from service $n$.

On the second line, print the numbers of these links in increasing order, separated by spaces. If $k = 0$, print an empty line.

## Constraints

$$2 \le n \le 2 \cdot 10^5, \qquad 1 \le m \le 4 \cdot 10^5, \qquad 1 \le u_i, v_i \le n.$$

Time limit: 1 second. Memory limit: 256 MB.

## Examples

**Input**
```
6 7
1 2
2 3
2 4
3 4
4 5
5 6
5 6
```

**Output**
```
2
1 5
```

**Explanation.** Links $2, 3, 4$ form the triangle $2$–$3$–$4$: if any one of them fails, services $2$ and $4$ stay connected. Links $6$ and $7$ duplicate each other. Only link $1$ (after its failure the gateway is isolated) and link $5$ (the only connection between the parts $\{1,2,3,4\}$ and $\{5,6\}$) are critical.
