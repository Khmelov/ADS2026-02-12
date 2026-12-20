# Token Bucket Tuning for a DNS Resolver

## Context

The company operates a public **recursive DNS resolver**. Clients — ISP networks, corporate resolvers, mobile apps, and end users — send it queries like "what is the IP of `example.com`?". The resolver answers from its own cache and, on a miss, walks up the DNS hierarchy (root servers, authoritative servers). Each query is **one small UDP packet** (typically 40–100 bytes) that costs the resolver a little CPU time (packet parsing, cache lookup, and on a miss — a network round-trip to an upstream). The query stream is **homogeneous and very dense**: a single node easily serves tens of thousands of queries per second.

**The problem is bursts.** The resolver must survive sharp spikes of homogeneous tiny queries without degrading.

To protect itself, the resolver runs a **per-client rate limiter** — a mechanism that caps the query rate from each client (or each subnet).

**What a token bucket is.** The rate limiter is implemented by a specific algorithm — a **token bucket**. Each client has a "bucket" of tokens. The bucket is refilled at rate $R$ tokens per second — this is the **average** throughput we are willing to grant the client. Each incoming query costs the client $1$ token: if a token is available, the resolver serves the query (answers it); otherwise the query is **rejected** (the resolver drops it or replies `REFUSED`; for our task it does not matter which). The bucket capacity $C$ is **how many tokens the client can accumulate in advance** and spend in a burst.

Before rolling out a new configuration, an engineer recorded traffic from one "problematic" client for some time: a sequence of query arrival times $t_1 \le t_2 \le \dots \le t_N$ in integer seconds. The refill rate $R$ is fixed by business requirements (this is the client's average bandwidth, not up for change). The **capacity $C$** is what we tune: we want the **smallest possible** capacity so that burst headroom is not inflated beyond what is needed, while still meeting the rejection budget.

Task: find the **minimum capacity $C \ge 1$** such that at most $K$ queries are rejected on the recorded trace. This lets us pick the limiter configuration with minimal burst headroom while respecting the rejection SLO.

With $N$ up to $2 \cdot 10^5$, naive enumeration of $C$ (running a simulation for every $C \in [1, N]$) is $O(N^2) \approx 4 \cdot 10^{10}$ operations — infeasible. A faster algorithm is needed.

## Input

- First line: three integers $N$, $K$, $R$ ($1 \le N \le 2 \cdot 10^5$, $0 \le K \le N$, $0 \le R \le 10^6$).
- Second line: $N$ integers $t_1, t_2, \dots, t_N$ ($0 \le t_1 \le t_2 \le \dots \le t_N \le 10^9$), space-separated — query arrival times in seconds.

## Output

A single integer — the minimum capacity $C \ge 1$ at which the number of rejected queries does not exceed $K$.

## Token Bucket Model (clarifications)

- **Immediately before the first query**, the bucket is **full**, i.e., it holds $C$ tokens.
- When processing query $i$ at time $t_i$:
  1. refill for the elapsed time $\Delta t = t_i - t_{i-1}$ (for $i = 1$ take $\Delta t = 0$): add $R \cdot \Delta t$ tokens, but the total number of tokens **must not exceed $C$** (capping);
  2. if tokens $\ge 1$ — serve the query and deduct $1$ token; otherwise reject it.
- If several queries share the same timestamp, $\Delta t = 0$ between them and no refill occurs. (For DNS this is normal: a client resolver may send a batch of queries, and the backend records timestamps with second granularity.)
- Tokens are integers (all inputs are integer, so no fractional values arise).

## Constraints

- $1 \le N \le 2 \cdot 10^5$
- $0 \le K \le N$
- $0 \le R \le 10^6$
- $0 \le t_1 \le t_2 \le \dots \le t_N \le 10^9$
- The product $R \cdot (t_N - t_1)$ can reach $10^{15}$ — use a 64-bit integer type.

## Example notes

**Example 1.** $N = 5$, $K = 0$, $R = 1$, $t = [0, 1, 2, 3, 4]$. With $C = 1$: at $t=0$ the bucket holds $1$ token, the query is served, the bucket is empty. At $t=1$, $1 \cdot 1 = 1$ token is refilled (capped at $C = 1$), the query is served again. And so on — all $5$ queries accepted. Answer: $1$.

**Example 2.** $N = 5$, $K = 0$, $R = 0$, $t = [0, 1, 2, 3, 4]$. With $R = 0$ there is no refill; to serve all $5$ queries we need $C = 5$. Answer: $5$.

**Example 3.** $N = 5$, $K = 2$, $R = 0$, $t = [0, 1, 2, 3, 4]$. We allow $2$ rejections. With $C = 3$ we serve $3$ queries and reject $2$ — within budget. With $C = 2$ we reject $3 > 2$. Answer: $3$.

**Example 4.** $N = 3$, $K = 1$, $R = 1$, $t = [0, 0, 5]$. A burst of two queries at $t=0$, then a pause and a single query at $t=5$ (a typical picture: a client sends a batch and then stays quiet for a while). With $C = 1$: at $t=0$ we serve the first query (bucket empty), the second query at $t=0$ — $\Delta t = 0$, no refill, bucket empty — reject ($1$ rejection). At $t=5$: $\Delta t = 5$, $1 \cdot 5 = 5$ tokens refilled, capped at $C = 1$, serve. Rejections $= 1 \le 1$. Answer: $1$.