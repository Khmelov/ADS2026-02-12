Problem Statement (EN, MD_KaTeX)
Configuration Rollout Confirmation

In a distributed cluster of 
𝑁
N services, a central coordinator 
𝑆
S (the control plane) is responsible for rolling out critical configuration updates (such as revoking compromised keys or toggling routing flags). The services are connected by 
𝑀
M unidirectional network links: a link from 
𝑢
u to 
𝑣
v delivers a message in 
𝑤
w milliseconds. Due to asymmetric routing, load-balancer rules, and cross-zone traffic, the latency in one direction may differ from the reverse direction, and a reverse link might not exist at all.

For a new configuration to take effect safely, simply broadcasting it is not enough. At time 
𝑡
=
0
t=0, the coordinator 
𝑆
S already holds the valid configuration and immediately begins sending it along all its outgoing links. For every other service 
𝑣
≠
𝑆
v

=S, the following rules apply:

Upon receiving the configuration for the first time at time 
𝑡
t, service 
𝑣
v spends 
𝑝
𝑣
p
v
	​

 milliseconds validating and applying it locally (schema check, local cache flush). Duplicate copies arriving later are ignored.
Once applied at time 
𝑡
+
𝑝
𝑣
t+p
v
	​

, service 
𝑣
v immediately:
forwards the configuration along all of its outgoing links;
emits a lightweight acknowledgment packet (ACK) addressed back to coordinator 
𝑆
S.
ACK packets are routed along directed network links without incurring configuration-application delays at intermediate nodes (transit nodes forward ACKs in 
0
0 ms; only the link latency 
𝑤
w along the path to 
𝑆
S counts).

Find the minimum time 
𝑇
T (in milliseconds) by which coordinator 
𝑆
S has received ACKs from all services 
𝑣
≠
𝑆
v

=S. If at least one service cannot receive the configuration or cannot deliver its ACK back to 
𝑆
S, output -1.

Input Format

The first line contains three integers 
𝑁
N, 
𝑀
M, and 
𝑆
S (
1
≤
𝑁
≤
10
5
1≤N≤10
5
, 
0
≤
𝑀
≤
2
⋅
10
5
0≤M≤2⋅10
5
, 
1
≤
𝑆
≤
𝑁
1≤S≤N) — the number of services, the number of directed links, and the coordinator's index.

The second line contains 
𝑁
N integers 
𝑝
1
,
𝑝
2
,
…
,
𝑝
𝑁
p
1
	​

,p
2
	​

,…,p
N
	​

 (
0
≤
𝑝
𝑖
≤
10
9
0≤p
i
	​

≤10
9
) — the local configuration apply time at each service in milliseconds (
𝑝
𝑆
p
S
	​

 is provided for format uniformity and is ignored, since 
𝑆
S already has the configuration applied at 
𝑡
=
0
t=0).

Each of the next 
𝑀
M lines contains three integers 
𝑢
𝑗
,
𝑣
𝑗
,
𝑤
𝑗
u
j
	​

,v
j
	​

,w
j
	​

 (
1
≤
𝑢
𝑗
,
𝑣
𝑗
≤
𝑁
1≤u
j
	​

,v
j
	​

≤N, 
1
≤
𝑤
𝑗
≤
10
9
1≤w
j
	​

≤10
9
), describing a directed link from service 
𝑢
𝑗
u
j
	​

 to service 
𝑣
𝑗
v
j
	​

 with latency 
𝑤
𝑗
w
j
	​

 milliseconds. Parallel links between the same pair of services and self-loops (
𝑢
𝑗
=
𝑣
𝑗
u
j
	​

=v
j
	​

) are allowed.

Output Format

Output a single integer — the minimum time 
𝑇
T by which every service 
𝑣
≠
𝑆
v

=S has applied the configuration and delivered its ACK to 
𝑆
S, or -1 if full confirmation is impossible.

(Note: the answer may exceed 
2
31
−
1
2
31
−1; use a 64-bit integer type.)