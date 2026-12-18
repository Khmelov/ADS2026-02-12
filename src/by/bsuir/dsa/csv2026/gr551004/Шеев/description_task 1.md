Infrastructure Load Monitoring
Context

An infrastructure monitoring system stores load estimates for a sequence of consecutive time intervals. When new data arrives, a dispatcher may need to adjust the estimates for an entire continuous range of intervals. The monitoring dashboard must also answer queries about the maximum load within a specified range.

When the number of intervals and operations is large, recalculating every affected element after each update or scanning the entire range for every query may be too slow. Your task is to implement an efficient processor that supports both types of operations.

For this problem, assume that all intervals have equal duration and are already ordered by time. Each update adds the same value to every element in the selected range. All operations are processed sequentially; parallel processing is not required.
Problem Statement

You are given a sequence of integers (a_1,a_2,\ldots,a_N), where (a_i) represents the load estimate for the (i)-th time interval.

You need to process (Q) operations of two types:

    1 l r x — increase every element (a_i) by (x) for all (l \le i \le r);

    2 l r — output the maximum value among (a_l,a_{l+1},\ldots,a_r).

Indices in the operations are 1-based. Updates modify the sequence and affect all subsequent operations.
Input Format

The first line contains two integers (N) and (Q) — the number of intervals and the number of operations.

The second line contains (N) integers (a_1,a_2,\ldots,a_N).

The next (Q) lines describe the operations:

    1 l r x, where (1 \le l \le r \le N) and (x) is an integer;

    2 l r, where (1 \le l \le r \le N).

Each operation is guaranteed to have one of the specified formats.
Output Format

For each operation of type 2, output one integer on a separate line — the maximum value in the specified range.

If there are no operations of type 2, the output should be empty.
Constraints

    (1 \le N \le 200,000);

    (1 \le Q \le 200,000);

    (-10^9 \le a_i \le 10^9);

    (-10^9 \le x \le 10^9);

    all intermediate and final values are guaranteed to fit in a signed 64-bit integer;

    all ranges are non-empty and lie within ([1,N]).

Example

Input

5 5
4 1 7 3 2
2 1 5
1 2 4 5
2 1 5
1 3 5 -10
2 2 5

Output

7
12
6

Explanation. Initially, the maximum value is (7). After the first update, the sequence becomes ([4,6,12,8,2]), so the next maximum is (12). After the second update, the values at positions 3 through 5 decrease by (10), and the maximum in the range ([2,5]) becomes (6).