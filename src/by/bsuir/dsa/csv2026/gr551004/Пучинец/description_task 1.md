# Auditing Balance in a Billing Ledger

A billing system stores a ledger of $n$ transactions for an account, in processing order. Each transaction is a type (`C` — top-up, `D` — charge) and an amount $x_i$ in cents. The signed value of a transaction is $a_i = +x_i$ for `C` and $a_i = -x_i$ for `D`. The balance after a transaction equals the balance before it plus $a_i$.

The ledger is regularly **corrected**: an operator or an anti-fraud service retroactively changes an already processed transaction. At the same time, auditors request **overdraft checks**: for a segment of the ledger they need to know how low the balance dropped. The ledger has grown to hundreds of thousands of records, so recomputing balances over the segment from scratch for every request is too slow ($O(nq)$ with $n, q = 2 \cdot 10^5$ is about $4 \cdot 10^{10}$ operations).

Formally, given an array $a_1, \ldots, a_n$, process $q$ operations of two types:

1. `U i T x` — correction: replace the $i$-th transaction with a transaction of type $T \in \{\texttt{C}, \texttt{D}\}$ and amount $x$.
2. `A l r b` — audit: the balance immediately before transaction $l$ is $b$. Transactions $l, l+1, \ldots, r$ are applied in order. Find
$$m = \min_{l \le k \le r}\left(b + \sum_{j=l}^{k} a_j\right),$$
that is, the minimum balance among the values **after** each of transactions $l, \ldots, r$. The value $b$ itself is not part of the minimum.

Operations are executed strictly in order; an audit sees the current state of the ledger.

**Input format**

A single line, values separated by one space:

- numbers $n$ and $q$;
- then $n$ pairs `T x` — the initial transactions of the ledger;
- then $q$ operations in the format `U i T x` or `A l r b`.

**Output format**

A single line. For each operation of type `A`, in order, print two tokens separated by a space:

- `OK m` if $m \ge 0$;
- `OVERDRAFT d`, where $d = -m$, if $m < 0$.

Answers to different audits are separated by a single space; there are no leading or trailing spaces.

**Constraints**

- $1 \le n, q \le 2 \cdot 10^5$;
- $T \in \{\texttt{C}, \texttt{D}\}$, $0 \le x_i \le 10^9$;
- $1 \le i \le n$, $1 \le l \le r \le n$;
- $0 \le b \le 10^{14}$;
- there is at least one operation of type `A`;
- all numbers are integers. Sums and answers exceed the 32-bit range (up to $2 \cdot 10^{14}$ in absolute value), use a 64-bit type (`long`).

Assumption: all amounts are in the same currency and the same units (cents); fees and exchange rates are not part of the model.

**Example**

Input:
```
5 5 C 100 D 30 D 80 C 50 D 20 A 1 5 50 A 1 5 0 U 3 D 20 A 1 5 0 A 3 4 10
```

Output:
```
OK 40 OVERDRAFT 10 OK 50 OVERDRAFT 10
```

*Explanation:* the ledger is $a = [100, -30, -80, 50, -20]$.

1. With $b = 50$ the balances after transactions $1..5$ are $150, 120, 40, 90, 70$. The minimum is $40$, the answer is `OK 40`.
2. With $b = 0$: $100, 70, -10, 40, 20$. The minimum is $-10$, the answer is `OVERDRAFT 10`.
3. After the correction $a_3 = -20$ with $b = 0$: $100, 70, 50, 100, 80$. The minimum is $50$, the answer is `OK 50`.
4. Segment $3..4$ with $b = 10$: $-10, 40$. The minimum is $-10$, the answer is `OVERDRAFT 10`.