# Range Shard Rebalancing

A distributed key-value store (in the style of Bigtable / HBase / CockroachDB) splits its key space into **shards** — disjoint key ranges. Shards are ordered by key and numbered from $1$ to $N$. Monitoring has recorded a load $w_i$ for every shard $i$: the number of requests to the shard during the last hour.

The cluster is being scaled to $K$ nodes, and the rebalancing planner must reassign shards to nodes. The store uses **range routing**: every node serves one **contiguous** segment of shards. The routing table is then just $K-1$ boundary keys, and a range scan over neighbouring keys does not jump between nodes. Segments are assigned from left to right: node $1$ gets the first segment, node $2$ the next one, and so on. Every node must receive **at least one** shard so that no capacity sits idle.

The load of a node is the sum of $w_i$ over its shards. The most loaded node determines the tail latency of the whole cluster, so the goal is to **minimize the maximum node load**.

There may be several optimal plans. To move less data, the planner chooses the plan in which node $1$ gets as many shards as possible. On a tie, it chooses the one in which node $2$ gets as many as possible, and so on (the lexicographically largest vector of segment sizes).

Assumptions:
- load is additive: a node's load is exactly the sum of its shards' loads;
- shards are indivisible and their order cannot be changed;
- data transfer cost, replication and heterogeneous nodes are ignored.

## Formal statement

You are given a sequence of integers $w_1, w_2, \ldots, w_N$ and a number $K$. Split it into $K$ **non-empty** consecutive segments with lengths $c_1, c_2, \ldots, c_K$ ($c_j \ge 1$, $\sum c_j = N$). The goal is to minimize

$$M = \max_{1 \le j \le K} S_j,$$

where $S_j$ is the sum of the elements of the $j$-th segment.

Find the minimum possible $M$. Among all splits that achieve it, output the one with the lexicographically largest vector $(c_1, c_2, \ldots, c_K)$.

## Input format

The first line contains two integers $N$ and $K$ — the number of shards and the number of nodes.

The second line contains $N$ integers $w_1, w_2, \ldots, w_N$ — shard loads in key order.

## Output format

On the first line output one integer $M$ — the minimum possible maximum node load.

On the second line output $K$ space-separated integers $c_1, c_2, \ldots, c_K$ — the number of shards of each node in order.

## Constraints

- $1 \le K \le N \le 2 \cdot 10^5$;
- $0 \le w_i \le 10^9$;
- the total load can reach $2 \cdot 10^{14}$, so $M$ and all sums require a 64-bit integer type;
- time limit is 1 second, memory limit is 256 MB.

## Examples

**Example 1**

Input:
```
7 3
4 2 7 1 3 5 2
```

Output:
```
10
2 2 3
```

**Example 2**

Input:
```
5 4
0 0 5 0 0
```

Output:
```
5
2 1 1 1
```

## Notes

**Example 1.** The split $[4, 2] \mid [7, 1] \mid [3, 5, 2]$ gives loads $6, 8, 10$, so the maximum is $10$. A load of $9$ is impossible. With threshold $9$, the segment holding shard $7$ is $[7]$, $[2, 7]$ or $[7, 1]$. In each case the tail on the right ($[1, 3, 5, 2]$ with sum $11$ or $[3, 5, 2]$ with sum $10$) needs two nodes, and the prefix on the left needs one more. That makes $4 > 3$ nodes. Node $1$ cannot take more than two shards: $4 + 2 + 7 = 13 > 10$.

**Example 2.** The minimum is $5$ — the load of the hottest shard. Node $1$ could take every shard, but then nothing would be left for the other three nodes. It takes the largest admissible amount — $2$ shards — leaving exactly one shard for each of nodes $2$, $3$ and $4$.
