# Cluster Server Reservation

**Time limit:** 2 seconds  
**Memory limit:** 256 MB

## Context

Teams in a company run heavy background jobs on a shared cluster: nightly reports, search index rebuilds, model training. To make sure there are enough servers for everyone, teams reserve them in advance by specifying a period and a number of servers. The reservation service must immediately reply whether a request is accepted.

Engineers also monitor idle capacity: if many servers remain unused, the cluster can be made smaller to save money.

The first version of the service stored the number of busy servers for every minute in an array and scanned the whole requested period for each command. With a one-year plan and $2 \cdot 10^5$ commands, this takes up to $10^{11}$ operations, and the service started to time out. You need to implement a fast version.

## Problem statement

The cluster has $C$ identical servers. The plan covers $T$ minutes numbered from $1$ to $T$. Initially, all servers are free.

Let $busy(t)$ be the number of servers reserved for minute $t$. Process $Q$ commands of two types in the given order:

- `RESERVE l r k` — a request for $k$ servers for every minute from $l$ to $r$ inclusive. The request is accepted if $busy(t) + k \le C$ for **every** minute $t$ in $[l, r]$. In that case, $busy(t)$ increases by $k$ for all $t \in [l, r]$. Otherwise, the whole request is rejected and the state does not change.
- `IDLE l r` — an idle capacity query: how many server-minutes are free from minute $l$ to minute $r$ inclusive, that is

$$\sum_{t=l}^{r} \bigl(C - busy(t)\bigr)$$

Assume that:

- accepted reservations are never cancelled or changed;
- the service must accept a request that satisfies the condition above and cannot reject it in favour of future requests;
- specific machines are assigned when a reservation starts, so only their number matters.

## Input format

The first line contains three integers $T$, $C$ and $Q$ — the number of minutes in the plan, the number of servers and the number of commands.

Each of the next $Q$ lines contains one command: `RESERVE l r k` or `IDLE l r`. All command parameters are integers separated by a single space.

## Output format

Print $Q$ lines — the answers to the commands in the order they are given:

- for `RESERVE` — `YES` if the request is accepted, or `NO` if it is rejected;
- for `IDLE` — one integer, the number of free server-minutes.

## Constraints

- $1 \le T \le 525\,600$ (the number of minutes in a year)
- $1 \le C \le 10^9$
- $1 \le Q \le 2 \cdot 10^5$
- $1 \le l \le r \le T$
- $1 \le k \le 10^9$; note that $k$ may be greater than $C$

The answer to `IDLE` can reach $525\,600 \cdot 10^9 \approx 5.3 \cdot 10^{14}$ and does not fit into a 32-bit type.

## Example

**Input**

```
10 4 8
RESERVE 1 5 3
IDLE 1 10
RESERVE 4 8 2
RESERVE 6 8 2
IDLE 4 7
RESERVE 8 10 2
RESERVE 8 8 1
IDLE 1 10
```

**Output**

```
YES
25
NO
YES
6
YES
NO
13
```

## Example explanation

1. All servers are free, so the request is accepted. Minutes $1$–$5$ now have $3$ busy servers each.
2. There are $4 \cdot 10 = 40$ server-minutes in total, $3 \cdot 5 = 15$ are busy, $25$ are free.
3. Minutes $4$ and $5$ already have $3$ busy servers, and $3 + 2 > 4$. The whole request is rejected, even though minutes $6$–$8$ have enough servers.
4. Minutes $6$–$8$ are free, so the request is accepted. They now have $2$ busy servers each.
5. Minutes $4$–$7$ have $3, 3, 2, 2$ busy servers, so $1 + 1 + 2 + 2 = 6$ server-minutes are free.
6. Minute $8$ has $2$ busy servers, and $2 + 2 \le 4$. Minutes $9$ and $10$ are free, so the request is accepted.
7. All $4$ servers are now busy at minute $8$, so the request is rejected.
8. $3 \cdot 5 + 2 \cdot 3 + 2 \cdot 3 = 27$ server-minutes are busy, $40 - 27 = 13$ are free.