# Prepaid Wallet: First Overdraft

A prepaid service (cloud hosting, a pay-per-call API) keeps a **ledger** for every account: deposits and charges in chronological order. Analytics and anti-fraud systems ask the ledger what-if questions: "if the wallet held $b$ right before operation $l$, at which operation within $[l, r]$ would it first go negative?"

In addition, the payment provider sends **corrections** (reversals): the amount of an already recorded operation is replaced by a new one. A ledger can reach $2 \cdot 10^5$ operations, and the number of requests and corrections is of the same order. Scanning the range linearly for every request costs $O(NQ)$, about $4 \cdot 10^{10}$ steps; recomputing prefix sums after every correction also costs $O(N)$. Requests must be answered faster.

## Statement

You are given a ledger of $N$ integers $a_1, a_2, \dots, a_N$ (amounts in the smallest currency unit; $a_i > 0$ is a deposit, $a_i < 0$ is a charge, $a_i = 0$ is a zero operation). Operations are applied strictly in increasing order of their indices.

Process $Q$ requests in the given order. There are two types:

- `1 i x` — correction: replace $a_i$ with $x$.
- `2 l r b` — what-if request: assume the balance right before operation $l$ equals $b$ and operations $l, l+1, \dots, r$ are applied one by one. The balance after operation $k$ is
$$
S_k = b + \sum_{j=l}^{k} a_j .
$$
Print the **smallest** $k \in [l, r]$ such that $S_k < 0$, or $-1$ if there is no such $k$.

A type 2 request does **not** modify the ledger, and the value $b$ is hypothetical and unrelated to other requests. An overdraft is a strictly negative balance: $S_k = 0$ is **not** an overdraft. The balance is checked only after operations $l..r$ (the initial value $b \ge 0$ is not checked). Fees, credit limits and currencies are ignored.

## Input Format

The first line contains integers $N$ and $Q$.

The second line contains $N$ integers $a_1, \dots, a_N$.

Each of the next $Q$ lines contains one request in the format `1 i x` or `2 l r b`.

## Output Format

For every type 2 request print one integer on a separate line: the index of the first operation with a negative balance, or $-1$.

## Constraints

- $1 \le N, Q \le 2 \cdot 10^5$;
- $|a_i| \le 10^9$ and $|x| \le 10^9$;
- $1 \le i \le N$;
- $1 \le l \le r \le N$;
- $0 \le b \le 10^{15}$;
- every test contains at least one type 2 request.

Time limit: 2 seconds. Memory limit: 256 MB.

Note: $|S_k|$ can reach about $1.2 \cdot 10^{15}$, so a 64-bit integer type (`long long`, `int64`) is required.

## Example

**Input**
```
5 6
100 -30 -80 50 -200
2 1 5 50
2 1 5 0
2 2 4 20
2 3 4 80
1 3 -10
2 1 5 0
```

**Output**
```
5
3
2
-1
5
```

## Explanation

1. $b=50$: balances $150, 120, 40, 90, -110$ — the first negative one is after operation $5$.
2. $b=0$: balances $100, 70, -10, \dots$ — operation $3$.
3. Operations $2..4$, $b=20$: the balance is $-10$ already after operation $2$.
4. Operations $3..4$, $b=80$: balances $0, 50$ — a balance of $0$ is not an overdraft, so the answer is $-1$.
5. Correction: $a_3 = -10$.
6. $b=0$: balances $100, 70, 60, 110, -90$ — operation $5$.
