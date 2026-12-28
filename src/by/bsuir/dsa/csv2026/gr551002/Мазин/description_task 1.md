# Monitoring Healthy Instances in a Cluster

A high-load web service is deployed on a cluster of $N$ compute instances (workers), numbered from $1$ to $N$. A real-time telemetry system tracks the number of active network connections $a_i$ on each instance $i$.

According to the Service Level Agreement (SLA), an instance is considered **healthy** if its number of active connections does not exceed a threshold $K$ (i.e., $a_i \le K$). Otherwise ($a_i > K$), the instance is considered **degraded**.

The load balancer and autoscaler operate on logical groups of instances corresponding to contiguous index ranges $[L, R]$. During peak traffic, instance states change thousands of times per second as some instances accept new connections while others complete requests and free up resources.

If each segment query $[L, R]$ linearly scans all instances in the range in $O(N)$ time, the monitoring system will fall behind real time under high load and fail to reroute traffic promptly. Your task is to implement a fast module for tracking healthy instances that supports point load updates and range count queries.

We assume that all events arrive sequentially in a single processing stream, metric delivery network delays are negligible, and the initial state of all $N$ instances is known before event processing begins.

## Input Format

The first line contains three integers $N$, $Q$, and $K$ ($1 \le N \le 2 \cdot 10^5$, $1 \le Q \le 2 \cdot 10^5$, $0 \le K \le 10^9$) — the number of instances in the cluster, the number of monitoring queries, and the active connection threshold for a healthy instance.

The second line contains $N$ integers $a_1, a_2, \dots, a_N$ ($0 \le a_i \le 10^9$) — the initial number of active connections on each instance.

The next $Q$ lines describe the queries. Each query is in one of two formats:
* `1 idx val` — update the number of active connections on instance $\text{idx}$ ($1 \le \text{idx} \le N$) to $\text{val}$ ($0 \le \text{val} \le 10^9$).
* `2 L R` — compute the number of healthy instances (those with $a_i \le K$) in the index range $[L, R]$ ($1 \le L \le R \le N$).

It is guaranteed that there is at least one query of the second type in the input.

## Output Format

For each query of the second type (`2 L R`), print a single integer on a separate line — the number of healthy instances in the range $[L, R]$.

## Constraints

* $1 \le N \le 2 \cdot 10^5$
* $1 \le Q \le 2 \cdot 10^5$
* $0 \le K \le 10^9$
* $0 \le a_i \le 10^9$, $0 \le \text{val} \le 10^9$
* $1 \le \text{idx} \le N$, $1 \le L \le R \le N$
* Expected complexity: $O(N + Q \log N)$ time and $O(N)$ space.

## Example

### Input

```text
6 5 100
80 120 100 50 200 95
2 1 6
1 2 90
2 1 4
1 4 150
2 3 6
```

### Output

```text
4
4
2
```

### Explanation

The healthy threshold is $K = 100$:
1. Initially, the load array is $[80, 120, 100, 50, 200, 95]$. Instances $1, 3, 4, 6$ satisfy $a_i \le 100$, giving $4$ healthy instances in $[1, 6]$.
2. After `1 2 90`, the array becomes $[80, 90, 100, 50, 200, 95]$. In $[1, 4]$, all $4$ instances are healthy.
3. After `1 4 150`, the array becomes $[80, 90, 100, 150, 200, 95]$. In $[3, 6]$, only instances $3$ and $6$ are healthy, giving $2$.