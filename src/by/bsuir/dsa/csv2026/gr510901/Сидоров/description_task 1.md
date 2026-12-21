# Minimum Account Balance on an Interval with Corrections

A cloud provider's billing service stores, for each customer, the history of balance changes grouped into $N$ consecutive time intervals (for example, minutes). The number $a_i$ is the total balance change during the $i$-th interval: top-ups are positive, charges are negative.

Historical data is occasionally corrected retroactively (for example, after a tariff recalculation), and auditors ask questions such as: "If the customer's balance at the start of interval $l$ was $b$, what was the minimum value it took at the end of intervals $l, l+1, \dots, r$?" This is needed to find out whether the customer went negative and how deep. Recomputing the balance by scanning the whole range for every query is too slow: with $N, Q$ around $2 \cdot 10^5$ that is about $4 \cdot 10^{10}$ operations.

You must process a stream of operations of two types:

1. `1 i x` — correct the data: set $a_i := x$.
2. `2 l r b` — audit query: print
$$\min_{l \le k \le r} \left( b + \sum_{j=l}^{k} a_j \right).$$

## Input Format

The first line contains two integers $N$ and $Q$ — the number of intervals and the number of operations.

The second line contains $N$ integers $a_1, a_2, \dots, a_N$.

Each of the next $Q$ lines contains one operation in one of the formats described above.

Constraints:

- $1 \le N, Q \le 2 \cdot 10^5$;
- $|a_i| \le 10^9$, $|x| \le 10^9$;
- $1 \le i \le N$, $1 \le l \le r \le N$;
- $0 \le b \le 10^{14}$;
- it is guaranteed that there is at least one operation of type 2.

Values $a_i$ and $b$ may be zero; values may repeat. Sums and answers may exceed the range of a 32-bit integer type.

## Output Format

For every operation of type 2, print one integer on a separate line — the answer to the query, in the order the queries appear in the input. Each answer takes into account all corrections (type 1 operations) that precede the query in the input.