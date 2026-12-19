Brief Theory (EN, MD_KaTeX)

The system is modeled as a weighted directed graph 
𝐺
=
(
𝑉
,
𝐸
)
G=(V,E) with 
𝑉
=
{
1
,
…
,
𝑁
}
V={1,…,N} and edge weights 
𝑤
≥
1
w≥1.

Forward phase (rollout and apply): Let 
ready
[
𝑣
]
ready[v] be the earliest time node 
𝑣
v finishes applying the configuration, with 
ready
[
𝑆
]
=
0
ready[S]=0. From node 
𝑢
u ready at 
ready
[
𝑢
]
ready[u], forwarding along edge 
(
𝑢
,
𝑣
)
(u,v) of weight 
𝑤
w reaches 
𝑣
≠
𝑆
v

=S at 
ready
[
𝑢
]
+
𝑤
ready[u]+w, so 
𝑣
v finishes applying at 
ready
[
𝑢
]
+
𝑤
+
𝑝
𝑣
ready[u]+w+p
v
	​

. Since 
𝑤
≥
1
w≥1 and 
𝑝
𝑣
≥
0
p
v
	​

≥0, the effective transition weight 
𝑤
′
(
𝑢
,
𝑣
)
=
𝑤
+
𝑝
𝑣
w
′
(u,v)=w+p
v
	​

 is non-negative. Thus, Dijkstra's algorithm from 
𝑆
S correctly computes 
ready
[
𝑣
]
ready[v] for all 
𝑣
∈
𝑉
v∈V (the greedy invariant holds: popping 
𝑣
v from the min-heap finalizes its minimum ready time).

Backward phase (ACK delivery): Each node 
𝑣
≠
𝑆
v

=S emits its ACK at time 
ready
[
𝑣
]
ready[v] and routes it to 
𝑆
S along the shortest path in 
𝐺
G using the original edge weights 
𝑤
w. Single-destination shortest paths to 
𝑆
S in 
𝐺
G are identical to single-source shortest paths from 
𝑆
S in the transposed graph 
𝐺
𝑇
G
T
 (obtained by reversing every edge 
(
𝑢
,
𝑣
,
𝑤
)
(u,v,w) to 
(
𝑣
,
𝑢
,
𝑤
)
(v,u,w)). A second Dijkstra run from 
𝑆
S on 
𝐺
𝑇
G
T
 computes 
ack
[
𝑣
]
ack[v] for all 
𝑣
v.

Result & Complexity: For 
𝑁
=
1
N=1, the answer is 
0
0. If either 
ready
[
𝑣
]
=
∞
ready[v]=∞ or 
ack
[
𝑣
]
=
∞
ack[v]=∞ for any 
𝑣
≠
𝑆
v

=S, return -1. Otherwise:
𝑇
=
max
⁡
𝑣
≠
𝑆
(
ready
[
𝑣
]
+
ack
[
𝑣
]
)
.
T=
v

=S
max
	​

(ready[v]+ack[v]).

Time complexity: 
𝑂
(
(
𝑁
+
𝑀
)
log
⁡
𝑁
)
O((N+M)logN) from two binary-heap Dijkstra runs.
Space complexity: 
𝑂
(
𝑁
+
𝑀
)
O(N+M) for adjacency lists of 
𝐺
G and 
𝐺
𝑇
G
T
, distance arrays, and the priority queue.
Integer width: the answer can reach 
≈
3
⋅
10
14
≈3⋅10
14
, requiring 64-bit integers (int64 / long long).