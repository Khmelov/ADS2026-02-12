# Elevator dispatcher: waiting time of requests — brief theory

## Key model

A request is a point in time and on the floor axis: $(t_i, f_i, d_i)$, where $t_i$ is the request moment, $f_i$ is the floor, and $d_i \in \{\text{up}, \text{down}\}$ is the direction. The elevator is a state $(\text{floor}, \text{dir}, \text{now})$. The simulation is a sequence of state transitions: "move to the nearest target in direction $\text{dir}$", "serve all requests on the floor in that direction", "reverse if there are no targets in the current direction". The destination floor is not modelled — this is the request-dispatching level, not passenger flow.

## Invariant

At any moment, the set of **active** requests is those with $t_i \le \text{now}$ that have not been served yet. The elevator moves to the nearest active request in the current direction; on the way it does not skip any floor with an active request in that direction. Hence: **the service order within one direction is the order of increasing $|f_i - \text{floor}|$ among active requests**, and the direction changes only when no active requests remain in the current direction. This invariant is exactly SCAN; it guarantees the elevator does not thrash and does not serve the opposite direction while there is work in the current one.

## Correctness argument

Correctness of the simulation follows from three facts:

1. **Progress.** At each step either at least one request is served (if a target exists), or the direction changes (if a target exists in the opposite direction), or the elevator waits for the next request (if there are no active ones). Thus, in a finite number of steps all $Q$ requests are served.
2. **SCAN compliance.** Choosing the target as `ceilingKey` (for `up`) or `floorKey` (for `down`) over the set of floors with active requests is exactly "the nearest request in the direction of motion". Reversal happens only when the current set is empty and the opposite one is not — exactly the SCAN rule.
3. **Time handling.** A request with $t_i > \text{now}$ does not participate in target selection; it is "pumped" into the sets as soon as $\text{now}$ reaches $t_i$. If a new request appears before the elevator reaches its current target, the step is limited by its appearance time — otherwise the elevator would pass the moment the request became active and violate the invariant "do not skip active requests on the way".

The service moment is `now` **before** adding the stop unit; waiting = `now − t_i`. A stop takes 1 time unit and shifts all subsequent moments by 1 — this is reflected in the code (`now += 1` after accumulating waiting times).

## Complexity

- **Time:** each request is pumped once ($O(Q)$), each stop is one `ceilingKey`/`floorKey`/`remove` in a `TreeMap` at $O(\log Q)$. The number of stops is $\le Q$. Total $O(Q \log Q)$. The bound $Q \le 2\cdot10^5$ matches this: $Q^2 \sim 4\cdot10^{10}$ does not pass, $Q\log Q \sim 3.6\cdot10^6$ passes with margin.
- **Memory:** two `TreeMap`s store at most $Q$ floors in total, plus the input arrays — $O(Q)$.
- **64-bit:** the sum of waiting times reaches $Q \cdot 10^9 \sim 2\cdot10^{14}$, which does not fit into `int`; `now`, `t[i]`, and the sum are `long`.

## Why `TreeMap`, not an array or a heap

An array of floors of size $N$ is impossible with $N \le 10^9$. A heap also gives $O(\log Q)$ for "nearest in direction", but lazy deletion does not make the code cleaner, while `TreeMap` provides `ceilingKey`/`floorKey` out of the box.