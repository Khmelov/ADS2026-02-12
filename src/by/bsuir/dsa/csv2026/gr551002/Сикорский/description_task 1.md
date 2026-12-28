# Maximum Balance Drawdown

A payment service maintains a ledger of operations on a merchant's settlement account. Each operation is an integer $a_i$ in minor currency units (for example, cents): a positive value is a credit, a negative value is a debit. Operations are numbered in processing order.

The risk-monitoring service controls liquidity. For a chosen period [l, r], it needs the **maximum drawdown** — the largest decline of the balance from its value at some moment to its value at a later moment within the period. The drawdown is measured in the same units and cannot be negative: if the balance only grows, the drawdown is zero.

The ledger is constantly corrected: an erroneous operation can be rewritten by replacing its amount. A correction affects exactly one position. With large volumes, recomputing a period from scratch becomes a bottleneck: for N, Q ~ 2·10^5, the naive algorithm performs about NQ ≈ 4·10^10 actions and does not fit the time limit.

Maintain two types of operations:

- replace the amount of one operation;
- compute the maximum drawdown on a range.

## Formalization

Given an array $a_1,\dots,a_N$ of integers. For a range $[l,r]$, let $m=r-l+1$ and define the prefix sums
$$
S_0=0,\qquad S_k=\sum_{t=1}^{k} a_{l+t-1},\quad 1\le k\le m.
$$
The maximum drawdown on the range is
$$
D(l,r)=\max_{0\le i\le j\le m}\left(S_i-S_j\right).
$$
For $i=j$ the difference is zero, so $D(l,r)\ge 0$. The initial balance before the period does not matter: $D(l,r)$ depends only on relative changes and is invariant under adding a constant to all $S_k$.

## Input Format

The first line contains two integers $N$ and $Q$ — the number of operations in the ledger and the number of requests to the system ($1\le N,Q\le 2\cdot 10^5$).

The second line contains $N$ integers $a_1,\dots,a_N$ ($|a_i|\le 10^9$).

The next $Q$ lines describe operations:

- `1 i x` — replace $a_i$ with $x$ ($1\le i\le N$, $|x|\le 10^9$);
- `2 l r` — output $D(l,r)$ ($1\le l\le r\le N$).

## Output Format

For each operation of type `2`, print one integer — the maximum drawdown $D(l,r)$ — on a separate line. Answers are printed in the order of requests.

## Constraints

- $1\le N,Q\le 2\cdot 10^5$;
- $|a_i|\le 10^9$, $|x|\le 10^9$;
- $1\le l\le r\le N$, $1\le i\le N$;
- all input values are integers;
- the answer and intermediate sums can reach $2\cdot 10^{14}$, so a 64-bit integer type is required (for example, `long long` in C++);
- time limit: 2 seconds; memory limit: 256 MB.

## Example

**Input:**
```text
6 5
5 -3 -4 6 -2 -5
2 1 6
2 2 5
1 3 -10
2 1 6
2 4 4
```

**Output:**
```text
8
7
14
0
```

## Example Explanation

For the range [1, 6], the prefix sums are 0, 5, 2, -2, 4, 2, -3. The maximum of $S_i-S_j$ is attained at $i=1$ (value 5) and $j=6$ (value -3): 5 - (-3) = 8.

For the range [2, 5], the values $a_2,\dots,a_5$ are -3, -4, 6, -2, and the prefix sums are 0, -3, -7, -1, -3. The maximum decline is 0 - (-7) = 7.

After replacing $a_3=-10$, the array is 5, -3, -10, 6, -2, -5, and the prefix sums are 0, 5, 2, -8, -2, -4, -9. The maximum decline is 5 - (-9) = 14.

For the range [4, 4], the only operation is 6, so the drawdown is 0.
