# Server Load Metrics Correction

## Task theme
**Section:** data structures  
**Subsection:** Segment Tree with Lazy Propagation  
**Level:** medium
## Context
A server-cluster monitoring system stores the number of requests processed during each minute of an observation period. The metrics array may contain up to several hundred thousand time intervals.

Because telemetry can arrive late or events can be reprocessed, previously stored values sometimes need to be corrected. For example, it may turn out that a counter overestimated the load by the same amount throughout a time interval. After applying a correction, the system must continue to answer analytics queries efficiently: how many requests were processed during an arbitrary range of minutes?

If every element of an interval is changed individually, one correction can take $O(N)$ time. With many operations, this leads to $O(NQ)$ time in the worst case and makes interactive analytics impractical.

Implement a data structure that supports adding a value to an entire interval and querying the sum over an interval.

## Problem Statement

You are given an array $A$ of $N$ integers. Element $A_i$ is the number of requests recorded during minute $i$.

Process $Q$ operations of two types:

- `A l r x` — add the integer $x$ to every element $A_l, A_{l+1}, \ldots, A_r$.
- `Q l r` — output the sum $A_l + A_{l+1} + \ldots + A_r$.

The indices $l$ and $r$ are 1-based, and $1 \le l \le r \le N$.

The corrections are guaranteed to have been validated by the data source: after every operation of type `A`, every array element remains in the inclusive range from $0$ to $10^{12}$. Negative values of $x$ are allowed.

## Input Format

The first line contains an integer $N$, the number of observed minutes.

The second line contains $N$ integers $A_1, A_2, \ldots, A_N$, the initial metric values.

The third line contains an integer $Q$, the number of operations.

Each of the next $Q$ lines contains one operation of one of the following types:

- `A l r x`, where $x$ is the value to add to every element in the specified interval;
- `Q l r`, asking for the sum of the elements in the specified interval.

## Output Format

For each operation of type `Q`, print the sum of the elements in the corresponding interval on a separate line.

If there are no operations of type `Q`, the program must produce no output.

## Constraints

- $1 \le N \le 2 \cdot 10^5$;
- $0 \le A_i \le 10^{12}$;
- $1 \le Q \le 2 \cdot 10^5$;
- $1 \le l \le r \le N$;
- $-10^9 \le x \le 10^9$;
- after every correction, $0 \le A_i \le 10^{12}$ for every $i$.

It is guaranteed that the sum over any interval fits in a signed 64-bit integer.

## Example

**Input:**
```text
5
1 2 3 4 5
4
Q 1 5
A 2 4 10
Q 2 3
Q 1 5
```

**Output:**
```text
15
25
45
```

**Explanation:**

Initially, the array is $[1, 2, 3, 4, 5]$. The first query returns the sum $15$.

Then operation `A 2 4 10` increases the second, third, and fourth elements by $10$. The array becomes $[1, 12, 13, 14, 5]$.

The sum from the second through the third element is $25$, and the sum of the entire array is $45$.

## Assumptions and Clarifications

- All operations are processed strictly in input order.
- An update includes both endpoints of its interval.
- Queries do not modify the array.
- Initial values and values after corrections are non-negative.
- 64-bit integers must be used for sums and pending updates.