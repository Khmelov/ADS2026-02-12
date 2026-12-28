## Step 1. Money without invoices

First forget about invoices and count how much money there is at the end of each day:

$$
F(t) = B + \sum_{j:\ t_j \le t} c_j .
$$

If $F(t) < 0$ on at least one day, there is not enough money even for the mandatory payments. Then the answer is `-1` and the first such day.

## Step 2. The ceiling

Suppose a tax must be paid on December 6. Then part of the money in the account on December 3 cannot be spent: it will be needed on the 6th. The ceiling shows how much can be spent:

$$
L(t) = \min_{t' \ge t} F(t').
$$

It is the smallest balance among day $t$ and all later days. All invoices due no later than $t$ together can take at most $L(t)$.

This gives a simple rule. A set of invoices can be paid on time if and only if, for every day $t$, the total of the invoices in the set due no later than $t$ is at most $L(t)$. Each invoice can then be paid on the last day of its term. Paying later is never worse: until money is spent, it stays in the account.

The figure shows example 1. $P(t)$ is how much the best plan has paid in total by the end of day $t$. The column height is $F(t)$, and the border between the blue and orange parts is at the ceiling $L(t)$.

![Example 1: what the end-of-day balance F(t) is made of](img/ceiling_en.png)

| Day (December 2026) | 1 | 2 | 3 | 4 | 5 | 6 |
|---|---|---|---|---|---|---|
| $F(t)$ | 100 000 | 100 000 | 250 000 | 250 000 | 250 000 | 130 000 |
| $L(t)$ | 100 000 | 100 000 | 130 000 | 130 000 | 130 000 | 130 000 |
| $P(t)$ | 0 | 100 000 | 100 000 | 100 000 | 130 000 | 130 000 |

## Step 3. The basket and the most expensive invoice

Go through the invoices from the earliest due date to the latest and put each one into a basket. If the total in the basket becomes larger than $L(d)$, where $d$ is the due day of the current invoice, throw the most expensive invoice out of the basket. At the end the basket holds the answer: $k$ is the number of invoices in it, $S$ is their total.

```
if F(t) < 0 on some day: print "-1 t" for the first such day
L = suffix minimum of F
basket = empty max-heap, total = 0
for each invoice (d, a) in increasing d:
    put a into the basket; total += a
    if total > L(d):
        total -= take the most expensive invoice out of the basket
print the basket size and total
```

A max-heap finds the most expensive invoice fast: $O(\log n)$ per operation.

Why throw out the most expensive one. One invoice has to go anyway, and the number of invoices in the basket drops by one whichever we pick. The most expensive one frees the most money for the next invoices.

More precisely, after every step this property holds (the invariant): among the invoices seen so far, no more invoices can be paid on time than the basket holds, and for any $r$, the $r$ cheapest invoices in the basket cost no more than any $r$ invoices that can be paid on time. The step-by-step check rests on two facts. Before a new invoice, the basket total is at most the previous ceiling, and the ceiling never decreases over time. So one removal is always enough, and removing the most expensive invoice keeps the property. This is the Moore-Hodgson algorithm (1968) for the problem "finish as many jobs on time as possible", with money in place of time.

## Why simple approaches fail

* Taking invoices in order of due dates while the money lasts: example 1 gives 2 invoices instead of 3.
* Comparing with $F(t)$ instead of $L(t)$: example 1 gives 4 invoices, and on December 6 the balance goes $70\,000$ kopecks below zero.
* An exact dynamic programming solution over the number of invoices is correct but runs in $O(n^2)$, about $2 \cdot 10^{10}$ operations for $n = 2 \cdot 10^5$.

## Complexity

Time $O(D + m + n \log n)$, where $D = 10^5 + 1$ is the number of days. Memory $O(D + n)$. Totals reach $3 \cdot 10^{14}$, so 64-bit numbers are needed.