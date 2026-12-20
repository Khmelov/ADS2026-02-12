# Cleaning Up Old Backups

## Context

A backup service stores disk backups of two kinds:

- a **full** backup can be restored on its own;
- an **incremental** backup contains only the changes relative to one earlier backup (its parent). Restoring it requires the backup itself, its parent, the parent's parent, and so on up to a full backup.

The storage is filling up, and the administrator is choosing how far back restoration must remain possible. If the threshold $T$ is chosen, then after the cleanup **every backup created at time $T$ or later** must still be restorable. All backups not required for this are deleted.

Simply deleting everything older than $T$ is not allowed: an old backup may belong to the restore chain of a new one. For each of $q$ candidate thresholds, determine how many bytes would be freed.

## Formal statement

There are $n$ backups numbered from $1$ to $n$ in order of creation. Backup $i$ has a creation time $t_i$, a size $s_i$ and a parent number $p_i$ ($p_i = 0$ for a full backup, otherwise $1 \le p_i < i$).

Backup $i$ is **required** for threshold $T$ if $t_i \ge T$ or it is the parent of a required backup. For each $T_j$, find the total size of the backups that are not required.

Queries are independent: nothing is actually deleted.

## Input format

- The first line contains two integers $n$ and $q$.
- Each of the next $n$ lines contains three integers $t_i$, $s_i$, $p_i$. The $i$-th of these lines describes backup $i$.
- Each of the next $q$ lines contains one integer $T_j$.

## Output format

Print $q$ lines. The $j$-th line contains the number of bytes freed for threshold $T_j$. If nothing can be deleted, print $0$.

## Constraints

- $1 \le n, q \le 2 \cdot 10^5$
- $1 \le t_i \le 10^9$, and $t_1 < t_2 < \dots < t_n$
- $1 \le s_i \le 10^9$
- $0 \le p_i < i$
- $0 \le T_j \le 2 \cdot 10^9$; values may repeat and come in any order

The answer can reach $2 \cdot 10^{14}$, so a 64-bit integer type is required.

## Assumptions

- Any number of incremental backups may depend on the same backup.
- Backups are not corrupted and cannot be merged or rebuilt.
- If there is no backup with $t_i \ge T$, all backups may be deleted.

## Example

Input:

```
4 4
1 100 0
2 10 1
3 100 0
4 5 2
4
5
1
3
```

Output:

```
100
215
0
0
```

For $T = 4$, backup 4 is required, and therefore so are backups 2 and 1. Only backup 3 is deleted. For $T = 5$ there are no new enough backups, so all $215$ bytes are freed.