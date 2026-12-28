# Club with a Limited Number of Machines

## Context

A computer club uses a booking service. The club has $K$ identical computers (machines) numbered $1, 2, \dots$. A client sends a request for a session with a start and an end time, and the service replies at once whether the request is accepted or rejected. The client gets a machine number not at booking time but at the moment the session starts.

The problem appears when many requests arrive during one day. If every new request is checked by scanning all previously accepted bookings, then $Q$ requests cost $O(Q^2)$ operations, which does not fit the time limit for $Q = 2 \cdot 10^5$. We need a check that does not recompute the occupancy from scratch.

## Statement

Time is given in the format `HH:MM` within one day. A session $[l, r]$ occupies a machine from minute $l$ through minute $r$ inclusive. After the session, the machine needs 4 minutes of cleaning, so in whole minutes the machine is occupied on the segment $[l, r+4]$. The next session on the same machine can start no earlier than $r+5$.

The club processes events in the order they arrive:

- `BOOK l r` is a request for the session $[l, r]$. Each request gets a number $n$: the first request has number 1, the second number 2, and so on. The number is assigned whether the request is accepted or rejected.
- `CANCEL n` cancels the request with number $n$.
- `TIME t` sets the current club time to $t$.

It is guaranteed that $l \le r$, that $l$ is not earlier than the current club time, and that the values in `TIME` events do not decrease.

**Acceptance.** A request is accepted if, for every minute $x \in [l, r+4]$, the number of accepted and not cancelled bookings occupying minute $x$ is strictly less than $K$. Otherwise the request is rejected.

**Cancellation.** An accepted booking can be cancelled if its session has not started yet. A cancelled booking no longer occupies a machine. A session that has started cannot be cancelled.

**Machine assignment.** A machine number is assigned only when the session starts. The event `TIME t` starts all accepted, not yet started bookings with $l \le t$, in increasing order of the pair $(l, n)$. Each such session gets the free machine with the smallest number. A machine is free at time $l$ if its last session finishes cleaning before $l$, that is, $r' + 4 < l$. Until the session starts, its machine is not fixed, so it may be changed.

## Input format

The first line contains two integers $Q$ and $K$: the number of events and the number of machines. The next $Q$ lines each contain one event: `BOOK l r`, `CANCEL n`, or `TIME t`.

## Output format

Lines are printed in the order the events are processed:

- accepted request: `REQUEST #n ACCEPTED`;
- rejected request: `REQUEST #n REJECTED`;
- event `TIME t`: the line `TIME HH:MM`, which is always printed, even if no session starts at that moment;
- session start: `REQUEST #n MACHINE k ASSIGNED`, these lines come right after the `TIME` line, in order $(l, n)$;
- cancellation: `REQUEST #n CANCELLED` or `REQUEST #n CANCELLATION IMPOSSIBLE`.

The line `REQUEST #n CANCELLATION IMPOSSIBLE` is printed if there is no request with that number, if the request was rejected, if the session has already started, or if the booking has already been cancelled.

## Constraints

- $1 \le Q \le 2 \cdot 10^5$
- $1 \le K \le 10^9$
- $00{:}00 \le l \le r \le 23{:}55$, so cleaning never goes past the end of the day
- all time values are integer minutes
- the number $n$ in `CANCEL` is an integer from $1$ to $10^9$; it may not match any request

## Example

Input:
```
6 2
BOOK 10:00 12:00
BOOK 10:00 11:40
TIME 10:00
BOOK 10:00 10:50
BOOK 12:05 13:20
TIME 12:05
```

Output:
```
REQUEST #1 ACCEPTED
REQUEST #2 ACCEPTED
TIME 10:00
REQUEST #1 MACHINE 1 ASSIGNED
REQUEST #2 MACHINE 2 ASSIGNED
REQUEST #3 REJECTED
REQUEST #4 ACCEPTED
TIME 12:05
REQUEST #4 MACHINE 1 ASSIGNED
```

Explanation. At `10:00` both machines are busy, so request 3 is rejected. It still gets number 3, and the next request gets number 4. Session 1 occupies machine 1 until `12:04`, so at `12:05` machine 1 is free and is given to request 4.