# Backup Route with One-Time Emergency Channel Use

A data transmission network consists of $N$ routers and $M$ directed links. Each link $(a, b)$ has a base transmission latency $w \ge 0$ (in milliseconds).

Some links may be available only in emergency mode. Such a link cannot be traversed in standard mode. The network controller can activate a backup mechanism to transmit a packet over that link, but doing so adds a fixed extra latency $K \ge 0$. Emergency mode may be activated on at most one link along the entire route from the source to the destination.

Find the minimum total latency required to deliver a packet from router $S$ to router $T$. Every link on the route must be traversed in a mode in which it is available: standard or emergency. Emergency mode may be used on at most one link in the entire route.

## Input Format

* The first line contains four integers: $N$, $M$, $S$, and $T$ ($2 \le N \le 10^5$, $0 \le M \le 2 \cdot 10^5$, $1 \le S, T \le N$, $S \ne T$) — the number of routers, the number of directed links, the source router, and the target router.
* The second line contains one integer $K$ ($0 \le K \le 10^9$) — the extra latency added when emergency mode is used on a link.
* Each of the next $M$ lines describes a directed link in the format `a b w is_emergency_only` ($1 \le a, b \le N$, $a \ne b$, $0 \le w \le 10^9$, $\text{is\_emergency\_only} \in \{0, 1\}$), where:
    * `a` and `b` are the start and end routers of the directed link;
    * `w` is the link's base transmission latency;
    * `is_emergency_only = 0` means the link is available in standard mode and traversing it costs $w$;
    * `is_emergency_only = 1` means the link is available only in emergency mode and traversing it costs $w + K$. Using this link consumes the route's single allowed emergency-mode use.

There may be multiple parallel directed links between the same ordered pair $(a, b)$. The graph may contain cycles.

## Output Format

* Output one integer — the minimum total latency from $S$ to $T$ among all valid routes.
* If no valid route from $S$ to $T$ exists, output `-1`.

## Constraints

* Time limit: up to $2.0$ seconds.
* Memory limit: up to $256$ MB.
* The answer may exceed $2^{31} - 1$, so use 64-bit integers (`long long` / `int64`).

## Example 1

**Input:**
4 4 1 4
5
1 2 10 0
2 4 10 0
1 3 2 1
3 4 100 0

**Output:**
20

**Explanation:** The route `1 -> 2 -> 4` uses only standard links, so its latency is $10 + 10 = 20$. The route `1 -> 3 -> 4` requires emergency mode on link `1 -> 3` and has latency $(2 + 5) + 100 = 107$. The minimum valid latency is $20$.

## Example 2

**Input:**
3 2 1 3
10
1 2 5 1
2 3 5 0

**Output:**
20

**Explanation:** Link `1 -> 2` is available only in emergency mode, so traversing it costs $5 + 10 = 15$. Link `2 -> 3` is available in standard mode and costs $5$. The route's total latency is $15 + 5 = 20$. Emergency mode is used exactly once.
