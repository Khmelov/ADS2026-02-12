# Log Deduplicator

## Problem Statement

A server monitoring system experienced a failure that caused
some log entries to be saved multiple times with cyclic shifts
of their characters.

Two log entries are considered identical if one can be obtained
from the other by performing any number of cyclic shifts,
including zero shifts.

A left cyclic shift is an operation that moves the first
character of a string to its end.

For example, the strings `abc`, `bca` and `cab` are considered
identical, while `abc` and `acb` are different.

Your task is to determine the number of unique log entries
after removing all duplicates, taking cyclic shifts into account.

## Input Format

The first line contains an integer $N$ — the number of log entries.

Each of the following $N$ lines contains one log entry $S_i$.

## Output Format

Print a single integer — the number of unique log entries
up to cyclic shifts.

## Example

### Input

```text
5
abc
bca
xyz
cab
zyx
```

### Output

```text
3
```

## Explanation

The log entries can be divided into three groups:

- `abc`, `bca`, `cab` — cyclic shifts of the same string.
- `xyz` — a unique entry.
- `zyx` — a unique entry that is not a cyclic shift of `xyz`.

Therefore, the number of unique log entries is **3**.
