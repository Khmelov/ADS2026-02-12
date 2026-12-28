# Elevator dispatcher

There are $N$ floors in a building (floors are numbered $1 \ldots N$) and one elevator. The elevator serves stop requests: each request is a time $t$, a floor $f$, and a direction $d \in \{\text{up}, \text{down}\}$. A request means "someone is waiting on floor $f$ to go in direction $d$". The destination floor is not modelled: a request is served at the moment the elevator stops at floor $f$ moving in direction $d$. The waiting time of a request is (service moment) $-$ (request moment).

The elevator follows the SCAN policy: it moves in its current direction, stopping at every floor with a request in that direction, until the last such request, then reverses. If there are no requests in the current direction but there are in the opposite one, it reverses immediately. If there are no requests at all, it stands still.

An elevator moving up serves only `up` requests; `down` requests on the same floor are served after reversing (and vice versa). Requests with $t_i > now$ do not yet exist for the elevator and are not considered when choosing a target.

**Input.** The first line contains $N$ ($2 \le N \le 10^9$), $Q$ ($0 \le Q \le 2\cdot10^5$), the initial floor $s$ ($1 \le s \le N$), and the initial direction $d_0 \in \{\text{up}, \text{down}\}$. The next $Q$ lines contain $t_i$, $f_i$, $d_i$ — the request moment ($0 \le t_i \le 10^9$, non-decreasing), floor ($1 \le f_i \le N$), and direction (`up`/`down`).

**Output.** A single integer — the sum of waiting times of all served requests (64-bit integer). If $Q=0$, print `0`.

**Constraints.** $2 \le N \le 10^9$, $0 \le Q \le 2\cdot10^5$, $0 \le t_i \le 10^9$. All requests are valid, including `down` on floor 1 and `up` on floor $N$: the elevator stops at them as at ordinary ones. The sum of waiting times may reach $Q \cdot 10^9 \sim 2\cdot10^{14}$, so a 64-bit integer (`long`) is required.

## Example

```text
Input:
10 3 4 up
0 6 up
0 9 up
0 1 down

Output:
23
```

**Explanation.** The elevator is on floor 4, moving up. 4→5 (1), 5→6 (2) — serves the request on floor 6, waiting time 2; stop, `now=3`. 6→7 (4), 7→8 (5), 8→9 (6) — serves the request on floor 9, waiting time 6; stop, `now=7`. No more requests upwards → reverse. Down: 9→8 (8), …, 2→1 (15) — serves the request on floor 1, waiting time 15. Sum = 2 + 6 + 15 = **23**.

## SCAN policy (pseudocode)

```text
state: floor, dir, time now
while there are unserved requests:
    if there is a request with t_i <= now in direction dir
       on a floor >= floor (for up) or <= floor (for down):
        target = the nearest such floor
        move one floor at a time towards target, increasing now by 1 per floor
        at each intermediate floor e:
            if there is a request with t_i <= now in direction dir on floor e:
                serve all such requests (waiting = now - t_i), now += 1 (stop)
        at target: serve all requests with t_i <= now in direction dir,
                   now += 1 (stop)
    else if there is a request with t_i <= now in the opposite direction:
        dir = opposite
    else:
        if there are unserved requests at all: dir = opposite
        else: stop
```

The exact order of processing simultaneous requests on the same floor and the "pick up on the way" rules are fixed by the pseudocode; the reference implementation below follows them.