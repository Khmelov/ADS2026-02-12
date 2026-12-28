# Backup Window Monitoring

The company **DataSafe** uses a distributed backup system. Each backup process runs within a specific time interval. Due to failures and overlapping schedules, these intervals may intersect.

Site Reliability Engineers (SREs) need to know when the system was **unprotected** (i.e., when no backup process was running) to raise an alert in time. Your task is to analyze the logs of completed processes and find the **longest period of time during which there was no active backup**.

## Input Format
The first line contains an integer $N$ ($1 \le N \le 10^5$) — the number of backup intervals.
The next $N$ lines contain pairs of integers $L_i$ and $R_i$ ($0 \le L_i < R_i \le 10^9$) — the start time and end time of the $i$-th backup process (in seconds since the start of the day).

It is guaranteed that the intervals may overlap, nest within each other, or be identical.

## Output Format
Print a single integer — the maximum length of the "vulnerability window" (in seconds) when no backup was running.

If the backup never stopped (the intervals completely cover each other), print `0`.

## Examples
**Input:**
```text
5
10 20
15 25
30 40
35 50
60 70
```
**Output:**
```text
10
```