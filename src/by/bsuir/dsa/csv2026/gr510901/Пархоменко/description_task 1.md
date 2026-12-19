# Peak CI Runner Demand

Teams reserve CI runners, machines that automatically build and test code. Each reservation occupies one runner for a specified time interval. Reservations can be added or canceled. To determine how many runners to provision, the scheduler reports the peak demand on request: the greatest number of simultaneous reservations in the current schedule.

The schedule is initially empty. Process the operations in input order. For each query, find the minimum number of identical runners needed to fulfill all reservations remaining in the schedule at their specified times.

## Input

The first line contains an integer $Q$, the number of operations. Each of the next $Q$ lines contains one operation. The operations are numbered from $1$ to $Q$.

- `ADD l r` adds a reservation for the interval $[l,r)$. The number of this operation becomes the reservation ID. The runner is occupied at times $t$ satisfying $l \le t < r$ and becomes available at time $r$.
- `CANCEL id` removes the reservation with ID $id$ from the schedule.
- `PEAK` queries the peak demand of the current schedule across the entire timeline.

## Constraints

- $1 \le Q \le 200\,000$.
- Each `ADD` operation specifies integer timestamps $0 \le l < r \le 10^{12}$. Timestamps are measured in seconds from the beginning of the timeline and may appear in any order.
- Each `CANCEL` operation refers to a previously added reservation that has yet to be canceled. Two different reservations may have identical intervals.
- The input contains at least one `PEAK` operation.

## Output

For each `PEAK` operation, print one integer on a separate line. Print the answers in query order. If the schedule is empty, print $0$.

## Example

**Input**

```text
9
PEAK
ADD 10 20
ADD 15 25
PEAK
CANCEL 3
ADD 20 30
PEAK
CANCEL 2
PEAK
```

**Output**

```text
0
2
1
1
```

After the first two additions, both reservations are active during $[15,20)$, so two runners are needed. After reservation $3$ is canceled, the remaining intervals are $[10,20)$ and $[20,30)$. At time $20$, the first runner is already available and can be used for the second reservation.