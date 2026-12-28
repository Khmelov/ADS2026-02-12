Ledger Overdraft Audit
A billing service stores, for each account, a ledger of operations in chronological order: the $i$-th operation changes the balance by $a_i$ cents ($a_i > 0$ is a deposit, $a_i < 0$ is a withdrawal). The ledger can be corrected retroactively (reversals, amount fixes), and the audit service must quickly answer queries of the form: "if the balance just before operation $l$ was $b$, what was the minimum balance reached while processing operations $l, l+1, \dots, r$, and what is the balance at the end?" The minimum balance is used to detect overdrafts and to compute overdraft fees.
There are up to $2 \cdot 10^5$ operations and as many queries. Recomputing a window naively in $O(r-l+1)$ per query gives $O(N \cdot Q)$ and violates the SLA, so a structure handling both corrections and queries in $O(\log N)$ is required.
Formal statement
You are given an array $a_1, \dots, a_N$ and $Q$ queries of two types:
`1 i x` — set $a_i := x$.
`2 l r b` — let $s_k = b + \sum_{j=l}^{k} a_j$ for $k \in [l, r]$ (the balance after operation $k$). Output two numbers:
$$m = \min_{l \le k \le r} s_k, \qquad f = s_r.$$
The balance $b$ before operation $l$ is not included in the minimum. Queries are independent: a type-2 query does not modify the ledger.
Input format
The first line contains integers $N$ and $Q$ ($1 \le N, Q \le 2 \cdot 10^5$).
The second line contains $N$ integers $a_i$ ($|a_i| \le 10^9$).
Each of the next $Q$ lines has one of the formats:
`1 i x` ($1 \le i \le N$, $|x| \le 10^9$);
`2 l r b` ($1 \le l \le r \le N$, $|b| \le 10^{15}$).
Output format
For every type-2 query, in order, print on a separate line two integers $m$ and $f$ separated by a space. If there are no type-2 queries, print nothing.
Constraints
Time limit: 1 second, memory limit: 256 MB. Values of $m$ and $f$ can reach $\approx 10^{15} + 2\cdot10^{14}$ in absolute value, so a 64-bit integer type is required.
Example
Input
```
5 5
100 -250 40 -30 200
2 1 5 0
2 2 4 50
1 2 -50
2 1 5 0
2 3 3 -100
```
Output
```
-150 60
-200 -190
50 260
-60 -60
```
Explanation. Query 1: balances are $100, -150, -110, -140, 60$, minimum $-150$, final $60$. Query 2: $b=50$, balances $-200, -160, -190$. After the correction $a_2 = -50$ the first window gives $100, 50, 90, 60, 260$. The last query has a single operation: $-100 + 40 = -60$.