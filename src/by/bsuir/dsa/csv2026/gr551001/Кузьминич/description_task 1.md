# Lowest-Latency Route

### Context

A service sends data between servers over a network. Some pairs of servers have a direct connection, and each connection has a measured latency in milliseconds. To choose a route for a packet, a router looks for a path with the smallest total latency.

The network may contain cycles and multiple possible routes, and some servers may not be reachable from one another. Trying every possible route is impractical because the number of paths can grow rapidly. Find the minimum latency efficiently.

### Problem

You are given a network with $N$ servers and $M$ direct connections. A connection between servers $u$ and $v$ has latency $w$ milliseconds. Connections are bidirectional and have the same latency in both directions. Multiple separate connections between the same pair of servers are allowed.

You are also given a source server $S$ and a destination server $T$. Find the minimum total latency among all routes from $S$ to $T$. A route's latency is the sum of the latencies of its connections. If it is impossible to reach $T$ from $S$, print `-1`.

Assume that latencies do not change during the search and add linearly; network congestion and packet loss are not considered. A route need not visit a server more than once: since all latencies are positive, revisiting a server would only increase the total.

### Input format

The first line contains two integers $N$ and $M$: the number of servers and the number of connections.

Each of the next $M$ lines contains three integers $u$, $v$, and $w$: a connection between servers $u$ and $v$ with latency $w$ milliseconds.

The last line contains two integers $S$ and $T$: the source and destination servers.

Servers are numbered from $1$ to $N$.

### Output format

Print one integer: the minimum total latency from $S$ to $T$, or `-1` if no route exists. If $S=T$, the answer is $0$.

### Constraints

- $1 \le N \le 2 \cdot 10^5$;
- $0 \le M \le 3 \cdot 10^5$;
- $1 \le u,v,S,T \le N$;
- $u \ne v$;
- $1 \le w \le 10^9$;
- the latency of any shortest route fits in a signed 64-bit integer.

### Example

**Input**
```text
5 6
1 2 4
1 3 2
3 2 1
2 4 5
3 4 8
4 5 3
1 5
```

**Output**
```text
11
```

**Explanation.** The route with the smallest total latency is $1 \to 3 \to 2 \to 4 \to 5$. Its latency is $2+1+5+3=11$ milliseconds.