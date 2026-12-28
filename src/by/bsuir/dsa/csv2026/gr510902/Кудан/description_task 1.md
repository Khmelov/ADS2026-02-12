# Paying invoices on time without a cash gap

A company pays its suppliers by invoices. Every invoice has a due date: it must be paid no later than a certain day. Sometimes customers send money to the company's account, and sometimes the company must pay a tax or salaries. A cash gap means the account balance has dropped below zero. It is not allowed on any day.

There may not be enough money for all invoices. Choose which invoices to pay on time so that there are as many of them as possible. If there are several such choices, take the one that spends less money.

The problem comes from our hackathon project, a banking assistant for small businesses. It took invoices in order of due dates while there was money, and sometimes that gave a bad answer (see example 1). A large company can have up to $2 \cdot 10^5$ invoices, so a slow $O(n^2)$ solution does not work.

## Rules

1. A day is an integer from $0$ to $10^5$: the number of the day counting from January 1, 1970. For example, $20788$ means December 1, 2026.
2. All amounts are integers in kopecks of the Belarusian ruble (100 kopecks make 1 BYN).
3. Before day $0$ the account holds $B$ kopecks.
4. There are $m$ known cash movements: on day $t_j$ the balance changes by $c_j$. If $c_j > 0$, money comes in. If $c_j < 0$, it is a mandatory payment, debited exactly on day $t_j$.
5. There are $n$ invoices. Invoice $i$ for amount $a_i$ can be paid on any day no later than $d_i$, and only in full. An unpaid invoice spends no money.
6. The balance is checked at the end of the day. Money that comes in on some day can be spent on the same day.

Let $S$ be the set of paid invoices and $p_i$ the payment day of invoice $i$. The balance at the end of day $t$ is

$$
R(t) = B + \sum_{j:\ t_j \le t} c_j \;-\; \sum_{i \in S:\ p_i \le t} a_i .
$$

It must hold that $R(t) \ge 0$ for every day $t$ from $0$ to $10^5$.

We assume that customer money arrives exactly on the given day, there are no fees or interest, and all invoices are equally valuable.

## What to output

* If even without paying any invoice some day has $R(t) < 0$, output `-1` and the first such day.
* Otherwise output two numbers `k S`. Here $k$ is the largest number of invoices that can be paid on time, and $S$ is the smallest total for which $k$ invoices can be paid on time. If no invoice can be paid, output `0 0`.

## Input format

The first line has three integers $n$, $m$, $B$.

Then $n$ lines follow, each with the due day $d_i$ and the amount $a_i$ of one invoice.

Then $m$ lines follow, each with the day $t_j$ and the amount $c_j$ of one cash movement.

The lines come in any order, and days may repeat. Identical invoice lines are different invoices.

## Output format

One line: two integers separated by a space.

## Constraints

* $1 \le n \le 2 \cdot 10^5$, $0 \le m \le 2 \cdot 10^5$;
* $0 \le B \le 10^{14}$;
* $0 \le d_i, t_j \le 10^5$;
* $1 \le a_i \le 10^9$, $1 \le |c_j| \le 10^9$;
* totals reach $3 \cdot 10^{14}$, so a 64-bit type is needed (`long` in Java, `long long` in C++);
* time 2 seconds, memory 256 MB.

## Examples

### Example 1

Input:
```
5 2 100000
20788 90000
20789 50000
20789 50000
20791 70000
20792 30000
20790 150000
20793 -120000
```

Output:
```
3 130000
```

These are December 1 to 6. The account holds 100 000 kopecks (1 000 BYN). Invoices: 90 000 due December 1, two of 50 000 due December 2, 70 000 due December 4, 30 000 due December 5. On December 3, 150 000 comes in. On December 6, a tax of 120 000 goes out.

All due dates are December 5 or earlier, and after the tax only $100\,000 + 150\,000 - 120\,000 = 130\,000$ is left for invoices. The four cheapest invoices cost $200\,000$, which is more. Of all sets of three invoices, only $50\,000$, $50\,000$ and $30\,000$ fit into $130\,000$. The balance at the end of December 1 to 6 is $100\,000$, $0$, $150\,000$, $150\,000$, $120\,000$, $0$.

If invoices are taken in order of due dates, the 90 000 invoice goes first, there is no money left for the two December 2 invoices, and only 2 invoices get paid.

### Example 2

Input:
```
1 3 50000
20788 10000
20789 -30000
20791 10000
20792 -40000
```

Output:
```
-1 20792
```

Even without paying the invoice, the balance at the end of days $20788$, $20789$, $20791$, $20792$ is $50\,000$, $20\,000$, $30\,000$, $-10\,000$. There is not enough money for the mandatory payments, and the first such day is $20792$.