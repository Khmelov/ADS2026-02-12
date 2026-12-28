# Load Balancer Simulator

## Description

In high-load applications, incoming user requests are distributed among multiple servers using a load balancer.

Consider a system consisting of $S$ servers. Each server has its own processing capacity represented by a positive integer $capacity_i$.

The load balancer uses the **Weighted Least Connections** strategy: each incoming request is assigned to the server with the lowest relative current load.

The relative load of a server is defined as:

$$
L_i = \frac{active_i}{capacity_i}
$$

where:
- $active_i$ is the number of requests currently being processed by the server;
- $capacity_i$ is the server's processing capacity.

Therefore, a server with higher capacity can handle more concurrent requests while maintaining a comparatively low relative load.

Each request is described by two parameters:

- $t_i$ — the request arrival time;
- $d_i$ — the request processing duration.

When a request arrives, the load balancer selects the server with the smallest value of $L_i$. If multiple servers have the same relative load, the server with the smallest identifier is selected.

After assigning a request, the number of active requests on the selected server increases by one.

When the request's processing time expires, it is considered completed, and the number of active requests on its server decreases by one.

**Event processing rules:**

1. Before assigning requests arriving at time $t$, all requests whose completion times are less than or equal to $t$ must be processed.
2. If multiple requests arrive at the same time, they are processed in their input order.
3. Each subsequent request takes into account the assignments made for previous requests with the same arrival time.

Initially, all servers are idle.

## Task

Given a list of servers and a sequence of incoming requests, simulate the load balancer's behavior.

For each request, determine the identifier of the server to which it is assigned.

## Input

The first line contains two integers $S$ and $N$ — the number of servers and the number of requests, respectively.

The second line contains $S$ integers $capacity_1, capacity_2, \ldots, capacity_S$ — the processing capacities of the servers.

Each of the next $N$ lines contains two integers $t_i$ and $d_i$ — the arrival time and processing duration of the corresponding request.

Requests are given in non-decreasing order of arrival time.

## Output

Print $N$ integers — the identifiers of the servers assigned to the requests.

Each identifier must be printed on a separate line. Server identifiers are 1-based.

## Constraints

$$
1 \leq S \leq 2 \cdot 10^5
$$

$$
1 \leq N \leq 2 \cdot 10^5
$$

$$
1 \leq capacity_i \leq 10^9
$$

$$
0 \leq t_i \leq 10^9
$$

$$
1 \leq d_i \leq 10^9
$$

$$
t_i \leq t_{i+1}
$$

All time and capacity values are integers.