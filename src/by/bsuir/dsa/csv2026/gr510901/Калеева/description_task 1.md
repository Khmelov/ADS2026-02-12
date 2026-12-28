
# Minimum Number of Hops Between Servers

A company's infrastructure monitoring system stores a network topology: servers are network nodes, and direct network connections are links between them. During diagnostics, an engineer needs to determine the minimum number of connections required to reach every other server from the monitoring server.

This task considers only the number of connections in a route. Assume that every connection works in both directions and has the same cost of one hop. Connection latency, bandwidth, and load are not considered.

Determine the minimum number of hops from a given starting server to every server in the network.

## Input Format

The first line contains three integers $N$, $M$, and $S$ — the number of servers, the number of connections, and the identifier of the starting server.

Each of the next $M$ lines contains two integers $u$ and $v$, representing a direct connection between servers $u$ and $v$. Every connection is bidirectional.

## Output Format

Print $N$ integers $d_1,d_2,\ldots,d_N$ on one line. The value $d_i$ is the minimum number of hops from server $S$ to server $i$.

If a server cannot be reached, print $-1$ for its distance. The distance from the starting server $S$ to itself is $0$.

## Constraints

- $1 \leq N \leq 200000$;
- $0 \leq M \leq \min(300000, N(N-1)/2)$;
- $1 \leq S \leq N$;
- $1 \leq u,v \leq N$;
- $u \neq v$;
- Each unordered pair of servers $(u,v)$ appears at most once.

The graph may be disconnected. It may contain cycles and isolated servers.

## Example

**Input:**
```text
5 4 1
1 2
1 3
2 4
3 4
```

**Output:**
```text
0 1 1 2 -1
```

**Explanation:**

Servers 2 and 3 can be reached from server 1 in one hop. The shortest route to server 4 contains two hops. Server 5 is not connected to the rest of the network, so its distance is $-1$.
