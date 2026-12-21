# Infrastructure Load Monitoring

## Context

An infrastructure monitoring system stores a load estimate for a sequence of time intervals. When new information arrives, an operator may adjust the estimate for an entire contiguous range of intervals. The monitoring dashboard must also answer queries asking for the maximum load over a specified range.

With many intervals and operations, updating every affected element individually or scanning an entire range for every query may be too slow. Implement an efficient processor for both operation types.

For this problem, assume that all intervals have equal duration and are already ordered by time. An update adds the same value to every element in the selected range. Operations are processed sequentially; parallel processing is not required.

## Problem statement

You are given a sequence of integers $a_1,a_2,\\ldots,a_N$, where $a_i$ is the load estimate for the $i$-th time interval.

Process $Q$ operations of two types:

- `1 l r x` — add $x$ to every element $a_i$ such that $l\\le i\\le r$;
- `2 l r` — print the maximum value among $a_l,a_{l+1},\\ldots,a_r$.

Operation indices are 1-based. Updates modify the sequence and affect all subsequent operations.

## Input format

The first line contains two integers $N$ and $Q$ — the number of intervals and the number of operations.

The second line contains $N$ integers $a_1,a_2,\\ldots,a_N$.

Each of the next $Q$ lines describes one operation:

- `1 l r x`, where $1\\le l\\le r\\le N$ and $x$ is an integer;
- `2 l r`, where $1\\le l\\le r\\le N$.

Every operation is guaranteed to have one of these formats.

## Output format

For each operation of type `2`, print one integer on a separate line: the maximum value in the requested range. If there are no type-2 operations, the output must be empty.

## Constraints

- $1\\le N\\le 200\,000$;
- $1\\le Q\\le 200\,000$;
- $-10^9\\le a_i\\le 10^9$;
- $-10^9\\le x\\le 10^9$;
- all intermediate and final values are guaranteed to fit in a signed 64-bit integer;
- every queried or updated range is non-empty and lies within $[1,N]$.

## Example

**Input**
```text
5 5
4 1 7 3 2
2 1 5
1 2 4 5
2 1 5
1 3 5 -10
2 2 5
```

**Output**
```text
7
12
6
```

**Explanation.** The initial maximum is $7$. After the first update, the sequence becomes $[4,6,12,8,2]$, so the next maximum is $12$. The second update subtracts $10$ from positions 3 through 5, making the maximum on range $[2,5]$ equal to $6$.
