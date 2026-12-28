# Synchronizing Atomic Clocks on Navigation Satellites

## Problem Statement

The accuracy of satellite navigation depends on the synchronization of atomic clocks. A timing error of $10$ nanoseconds results in a distance measurement error of approximately $3$ meters.

A ground control center receives pairwise measurements of satellite clock offsets. The system must verify the consistency of incoming measurements, detect contradictions, and determine time differences between satellites.

As the number of measurements increases, repeatedly traversing the graph for each query may require $O(Q^2)$ operations. The system must process incoming data efficiently without recomputing all relationships.

The system consists of $N$ satellites. Each satellite $i$ has an unknown integer time offset $x_i$ measured in nanoseconds. All measurements are assumed to be exact, and the offsets remain constant.

Process $Q$ commands of two types in the given order:

- `SYNC a b d` — register the measurement $x_b-x_a=d$. If it is consistent with previously accepted measurements, print `OK`. Otherwise, print `CONFLICT` and reject the new measurement.
- `DIFF a b` — determine the difference $x_b-x_a$. If it cannot be uniquely determined, print `UNKNOWN`.

Initially, no measurements are available. Repeated consistent measurements are allowed. The time difference between a clock and itself is always zero.

## Input

The first line contains two integers $N$ and $Q$ — the number of satellites and commands.

Each of the following $Q$ lines contains one command in the format `SYNC a b d` or `DIFF a b`.

## Output

For each command, print the corresponding result on a separate line: `OK`, `CONFLICT`, `UNKNOWN`, or an integer representing the time difference in nanoseconds.

## Constraints

- $1 \le N \le 1024$
- $1 \le Q \le 3500$
- $1 \le a,b \le N$
- $-10^9 \le d \le 10^9$

Use 64-bit integers to calculate cumulative time offsets.

## Example

**Input**

```text
4 5
SYNC 1 2 5
SYNC 2 3 3
DIFF 1 3
SYNC 1 3 15
DIFF 1 4
```

**Output**

```text
OK
OK
8
CONFLICT
UNKNOWN
```

## Explanation

The first two measurements imply that $x_3-x_1=5+3=8$. The measurement with a value of $15$ contradicts this result and is rejected. The time difference between satellites $1$ and $4$ is unknown.