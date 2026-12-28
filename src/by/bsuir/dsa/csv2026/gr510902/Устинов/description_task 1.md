# Duplicate Events Before Black Friday

On the night before Black Friday, the server writes event identifiers to a log. Due to a failure, some events were recorded several times. You need to count how many log entries are redundant: an entry is redundant if the same identifier has already appeared earlier in the log.

## Input

The single line contains an integer n (1 ≤ n ≤ 10^6) — the number of entries in the log — followed by n integers a1, a2, ..., an (0 ≤ ai ≤ 10^9) — the event identifiers in the order they were written.

## Output

Print a single integer — the number of redundant entries.

## Example

Input:
```
7 5 3 5 7 3 3 1
```

Output:
```
3
```

Explanation: the redundant entries are the second occurrence of 5 and the second and third occurrences of 3.

## Constraints

1 ≤ n ≤ 10^6, 0 ≤ ai ≤ 10^9.