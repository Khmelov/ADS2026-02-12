# Credit Limit Monitoring over a Transaction Stream

In fintech and billing, it is important to track the maximum drawdown of a client's balance over a period so that risk control triggers in time and the credit limit is not exceeded. With millions of transactions, manually scanning each query is too slow, so a data structure for fast range minimum queries is required.

A billing service maintains a client's account. Transactions pass through the account: top-ups (plus) and charges (minus). The balance after each transaction is the sum of all changes from the beginning.

The risk-control service wants to know how deeply the balance dropped below its value at the start of a given range. If the balance only grew, the drawdown is zero.

Formally: given balance changes d[1], d[2], ..., d[N]. The balance after the i-th transaction is B[i] = d[1] + ... + d[i], with B[0] = 0. For each query [l, r], output max(0, B[l-1] - min(B[i] for l <= i <= r)).

**Input.** The first line contains the integer N, the number of transactions (1 <= N <= 200000). The second line contains N integers d[1], d[2], ..., d[N] — these are the transactions themselves, separated by spaces (|d[i]| <= 10^9). The third line contains the integer Q, the number of queries (1 <= Q <= 200000). Each of the following Q lines contains two integers l and r — the transaction indices defining the query boundaries (1 <= l <= r <= N).

**Output.** For each query, output one integer on a separate line.

**Constraints.** Sums may exceed the 32-bit range — use a 64-bit type.

**Example.**

Input:
4
100 -150 50 -20
2
1 2
2 4

Output:
50
150

The first number 4 is the number of transactions. The next line contains the transactions themselves: #1 = +100, #2 = -150, #3 = +50, #4 = -20. The number 2 on the third line is the number of queries. The query 1 2 means "take transactions #1 through #2", and the query 2 4 means "#2 through #4".

Balances after each transaction: 0, 100, -50, 0, -20.

For the query 1 2, the balance before transaction #1 is 0, the minimum inside the range is -50, so the drawdown is 0 - (-50) = 50.

For the query 2 4, the balance before transaction #2 is 100, the minimum inside the range is -50, so the drawdown is 100 - (-50) = 150.