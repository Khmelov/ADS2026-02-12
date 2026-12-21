# Minimum Server Rental and Scaling Cost

## Context and Problem Statement

Traffic to a web service (such as an online store or a multiplayer game) fluctuates throughout the day. To avoid slowdowns during peak hours while keeping costs low at night, the number of running servers is adjusted every hour over a horizon of $T$ hours. From traffic forecasts, we know the minimum number of servers $r_t$ required during hour $t$ ($1 \le t \le T$).

Before hour $1$ begins, $s_0$ servers are already running ($k_0 = s_0$). At the start of each hour $t$, the system chooses a new active server count $k_t \ge r_t$, incurring three types of cost:

* **rental:** each server running during hour $t$ costs $c_{\text{hold}}$;
* **startup:** when increasing capacity ($k_t > k_{t-1}$), starting each new server (booting and loading data) costs $c_{\text{boot}}$;
* **shutdown:** when decreasing capacity ($k_t < k_{t-1}$), cleanly turning off each extra server (migrating active users and saving state) costs $c_{\text{stop}}$.

Always setting $k_t = r_t$ wastes money during brief traffic dips (e.g., `5 → 1 → 5`) on turning servers off and right back on — sometimes it is cheaper to leave extra servers running. Conversely, during long dips it is better to shut down some or all extra servers. Directly checking candidate schedules across hours is too slow and exceeds the time limit (1 s / 256 MB).

Find the minimum total server cost over all $T$ hours.

### Formal Model and Assumptions

1. Given integers $T, s_0$, positive costs $c_{\text{hold}}, c_{\text{boot}}, c_{\text{stop}}$, and an array $r_1, \dots, r_T$.
2. Choose integers $k_1, \dots, k_T$ ($k_t \ge r_t$ for all $1 \le t \le T$, $k_0 = s_0$) minimizing:

$$
\sum_{t=1}^{T} \Big( k_t \cdot c_{\text{hold}} + \max(0, k_t - k_{t-1}) \cdot c_{\text{boot}} + \max(0, k_{t-1} - k_t) \cdot c_{\text{stop}} \Big)
$$

3. **Assumptions:** starting and stopping servers before an hour happens instantaneously; remaining servers do not need to be shut down after hour $T$.

## Input Format

* Line 1: integers $T$ and $s_0$ — number of hours and initial number of running servers.
* Line 2: integers $c_{\text{hold}}, c_{\text{boot}}, c_{\text{stop}}$ — hourly rental, startup, and shutdown cost per server.
* Line 3: $T$ integers $r_1, \dots, r_T$ — minimum required servers for each hour.

## Output Format

Print a single integer — the minimum total cost across all $T$ hours.

## Constraints

* $1 \le T \le 2000$, $0 \le s_0, r_t \le 2000$
* $1 \le c_{\text{hold}}, c_{\text{boot}}, c_{\text{stop}} \le 10^9$
* The answer does not exceed $5 \cdot 10^{15} > 2^{31} - 1$; use a 64-bit integer type (`long` / `int64`).

## Examples

### Example 1

**Input:**
```text
3 0
10 100 50
5 1 5
```

**Output:**
```text
650
```

**Explanation:** Start $5$ servers ($500$) and keep them running for all $3$ hours ($3 \cdot 5 \cdot 10 = 150$), avoiding shutdown/startup at hour $2$ (which would cost $1210$).

### Example 2

**Input:**
```text
5 10
20 50 30
10 1 1 4 8
```

**Output:**
```text
900
```

**Explanation:** Reduce from $10$ to $8$ servers at hour $2$ and hold $8$ until the end: $10 \cdot 20 + 2 \cdot 30 + 4 \cdot 8 \cdot 20 = 900$ (cheaper than holding $10$ for $1000$ or matching $r_t$ for $1100$).

### Example 3

**Input:**
```text
4 5
1 100 100
5 0 0 0
```

**Output:**
```text
20
```

**Explanation:** Shutting down $5$ servers costs $500$, whereas leaving them running costs only $4 \cdot 5 \cdot 1 = 20$.