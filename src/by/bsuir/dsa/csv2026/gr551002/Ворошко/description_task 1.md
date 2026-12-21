# Blast Radius in a Message Broker

In a large microservices architecture, services communicate asynchronously via a message broker (such as Apache Kafka or RabbitMQ). The system consists of $N$ microservices and $K$ topics (event streams). Each service can publish events to some topics and subscribe to read events from some topics.

After a recent release, a critical bug is discovered in microservice $S$: it starts publishing malformed events to every topic it writes to. Whenever another microservice reads at least one malformed event from a subscribed topic, it also fails and begins propagating corrupted data to all of its output topics, and so on.

The SRE team is building an incident-analysis tool to evaluate the **blast radius** of a failure originating at $S$ and check whether a critical microservice $T$ (e.g., the payment gateway) is affected and how quickly the failure reaches it.

A naive approach — materializing a direct service-to-service dependency graph by adding an edge $u \to v$ whenever $u$ writes to a topic that $v$ reads from — does not scale. Production systems have popular shared topics (such as an audit bus or a global user-event stream) with tens of thousands of publishers and subscribers. If $5 \cdot 10^4$ services write to a topic and $5 \cdot 10^4$ services read from it, materializing all pairs $(u, v)$ creates $2.5 \cdot 10^9$ edges, resulting in $O(N^2)$ time complexity and an `OutOfMemoryError`.

## Formal Problem Statement

Microservices are numbered from $1$ to $N$, and topics are numbered from $1$ to $K$.

A failure propagates from microservice $u$ to microservice $v$ in **$1$ propagation step** if there exists at least one topic $t$ such that $u$ writes to $t$ and $v$ reads from $t$. At step $0$, only microservice $S$ is affected.

Find:
1. The minimum number of propagation steps required for the failure to reach microservice $T$ from $S$ (if $S = T$, the distance is $0$; if $T$ is unreachable from $S$, output $-1$).
2. The total number of distinct microservices (including $S$ itself) that can be affected by the failure originating at $S$.

## Input Format

The first line contains four integers $N, K, W, R$ — the number of microservices, the number of topics, the number of write links, and the number of read links.

The second line contains two integers $S$ and $T$ — the source faulty microservice and the target critical microservice.

The next $W$ lines describe write links: two integers $u_i$ and $t_i$, meaning microservice $u_i$ writes to topic $t_i$.

The next $R$ lines describe read links: two integers $v_j$ and $c_j$, meaning microservice $v_j$ reads from topic $c_j$.

The input may contain duplicate pairs $(u_i, t_i)$ or $(v_j, c_j)$ (for example, when multiple modules of the same service access the same topic), and a service may both write to and read from the same topic.

## Output Format

Print two space-separated integers: the minimum number of propagation steps from $S$ to $T$ (or $-1$ if $T$ is unreachable) and the total number of affected microservices.

## Constraints

- $1 \le N, K \le 2 \cdot 10^5$
- $0 \le W, R \le 2 \cdot 10^5$
- $1 \le S, T \le N$
- $1 \le u_i, v_j \le N$
- $1 \le t_i, c_j \le K$

## Examples

### Example 1

**Input**
```text
6 3 5 5
1 4
1 1
2 2
3 3
1 3
4 1
2 1
3 2
4 3
5 2
1 1
```
**Output**
```text
1 5
```

### Example 2

**Input**
```text
4 2 3 3
1 4
1 1
2 1
3 2
2 1
4 2
3 2
```
**Output**
```text
-1 2
```