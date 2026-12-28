# Merging Error Reports

After a mobile app release, a monitoring service collected failure reports. The same bug can surface on different screens. While developers investigate, the on-call engineer needs to know how many failures have been linked to a bug and when the earliest one occurred.

When a developer confirms that two failures share a cause, the service merges all reports associated with them. With many such confirmations, scanning the entire archive for each query becomes too expensive.

## Task

The archive contains $N$ reports numbered from $1$ to $N$. Each describes one failure. The timestamp $t_i$ records when the failure in report $i$ occurred, in milliseconds since the Unix epoch. Initially, each report forms its own group.

Process $Q$ commands in the given order.

- `MERGE a b` merges the groups containing reports $a$ and $b$. If they already belong to the same group, nothing changes. The case $a=b$ is allowed.
- `COUNT a` prints the number of reports in the current group containing report $a$.
- `FIRST a` prints the minimum timestamp in the current group containing report $a$.

After a merge, any report number from either group refers to the combined group. Reports are never added or removed, and groups never split. Timestamps may repeat and may appear in any order. Equal timestamps alone do not cause a merge.

## Input

The first line contains two integers $N$ and $Q$. The second line contains $N$ integers $t_1,\ldots,t_N$ in report number order. Each of the next $Q$ lines contains one command. Command arguments are integer report numbers. At least one command is either `COUNT` or `FIRST`.

## Output

For each `COUNT` or `FIRST` command, print one integer on a separate line in query order. Use the group as it exists at the time of the query. For `FIRST`, print the timestamp in milliseconds once, even if several reports share the minimum. The `MERGE` command produces no output.

## Constraints

- $1 \le N \le 2 \cdot 10^5$
- $1 \le Q \le 2 \cdot 10^5$
- $0 \le t_i \le 10^{13}$
- $1 \le a,b \le N$

Use 64-bit integers for timestamps.

## Example 1

**Input**

```text
6 12
1700000000400 1700000000100 1700000000300 1700000000200 1700000000100 1700000000900
COUNT 3
MERGE 1 3
FIRST 1
MERGE 4 2
MERGE 3 4
COUNT 2
FIRST 3
MERGE 2 1
COUNT 1
MERGE 5 2
FIRST 5
COUNT 6
```

**Output**

```text
1
1700000000300
4
1700000000100
4
1700000000100
1
```

After `MERGE 3 4`, the groups $\{1,3\}$ and $\{2,4\}$ form a single group of four reports. Report $2$ records the earliest failure. The command `MERGE 2 1` has no effect. Report $5$ has the same timestamp as report $2$, so adding it leaves the minimum unchanged. Report $6$ stays in its own group.

## Example 2

**Input**

```text
1 1
0
FIRST 1
```

**Output**

```text
0
```

The only failure occurred at time $0$, which is a valid timestamp.