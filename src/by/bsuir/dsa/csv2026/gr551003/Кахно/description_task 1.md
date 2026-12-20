# Fair On-Call Schedule

## Context

A team keeps a service running around the clock and plans its on-call schedule $D$ days ahead. Different days need different numbers of people: one on an ordinary day; a primary, a backup and a few more before a major release or a sale.

Every engineer has days when they can be on call (the rest is vacation, study, other projects) and a personal limit of shifts for the whole period. A schedule is **fair** if all shifts are covered, the limits are respected, and the busiest engineer has as few shifts as possible.

The greedy rule "assign whoever has the fewest shifts so far" does not work: an early assignment may use up the only person who can cover a later day.

## Model

There are $N$ engineers and $D$ days. Day $j$ needs exactly $r_j$ engineers from the set of available ones $A_j$. An engineer takes at most one shift per day. Over the whole period engineer $i$ gets at most $c_i$ shifts.

The **load of a schedule** is the largest number of shifts held by one engineer.

- If all shifts can be covered, find the minimum possible load $L$.
- Otherwise print $-1$ and $F$, the largest number of shifts that can be covered while respecting all restrictions (at most $r_j$ engineers on day $j$).

You do not need to print the schedule itself.

## Input format

- Line 1: two integers $N$ and $D$.
- Line 2: $N$ integers $c_1, \ldots, c_N$.
- Line 3: $D$ integers $r_1, \ldots, r_D$.
- Then $D$ lines. Line $j$ of these starts with $k_j = |A_j|$, followed by $k_j$ distinct engineer numbers (from $1$ to $N$) in arbitrary order. If $k_j = 0$, the line contains only $0$.

## Output format

One line: the number $L$ if all shifts can be covered, otherwise two numbers `-1 F` separated by a space.

## Constraints

- $1 \le N, D \le 100$
- $0 \le c_i \le D$
- $0 \le r_j \le N$
- $0 \le k_j \le N$, $K = \sum k_j \le 2000$
- If all $r_j = 0$, the answer is $0$
- Time limit: 2 s (Java); memory limit: 256 MB

## Examples

**Input 1**

```
3 4
3 3 1
2 1 1 1
2 1 2
2 1 3
2 1 2
2 2 3
```

**Output 1**

```
2
```

**Input 2**

```
3 4
1 1 1
2 1 1 1
2 1 2
2 1 3
2 1 2
2 2 3
```

**Output 2**

```
-1 3
```

## Explanation of the examples

In the first example three engineers must cover $5$ shifts, so $L \ge 2$. A schedule with load $2$ exists: day 1 — engineers 1 and 2, day 2 — engineer 3, day 3 — engineer 1, day 4 — engineer 2.

In the second example each engineer can take only one shift, so at most $3$ of the $5$ shifts are covered.