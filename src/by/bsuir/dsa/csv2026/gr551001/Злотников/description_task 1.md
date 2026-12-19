# Branch Rollout: Minimum Starting Capital

A company plans to open a network of $n$ branches numbered $1$ through $n$, forming a **rooted tree** with headquarters at vertex $1$. Every branch $v$ ($2 \le v \le n$) reports to a parent branch $p_v$ ($1 \le p_v < v$) and can be opened **only after** $p_v$ has already been opened.

Branches are opened one at a time. Launching branch $v$ happens in two steps:
1. First, the company invests $a_v$ units of capital (decreasing the account balance by $a_v$).
2. Immediately upon launch, the branch yields a one-time revenue $b_v$ (increasing the account balance by $b_v$).

Starting with an initial capital $H_0 \ge 0$, the company must open **all $n$ branches** in some valid topological order such that the **account balance never drops below $0$** at any moment (in particular, right after investing $a_v$ and before receiving $b_v$).

Find the **minimum starting capital $H_0$** required to roll out the entire network.

## Input Format

The first line contains an integer $n$ ($1 \le n \le 2 \cdot 10^5$) — the number of branches.

The next $n$ lines describe branches $v = 1, 2, \dots, n$. Each line contains three integers $p_v, a_v, b_v$:
- for headquarters ($v = 1$), $p_1 = 0$;
- for every other branch ($2 \le v \le n$), $1 \le p_v < v$;
- $0 \le a_v, b_v \le 10^9$.

## Output Format

Print a single integer — the minimum starting capital $H_0$.

## Examples

### Example 1

**Input:**
```text
4
0 10 0
1 100 0
2 0 500
1 400 0
```

**Output:**
```text
110
```

**Explanation:** After opening headquarters $1$ (cost $10$), it is optimal to invest in branch $2$ ($a_2 = 100$) first to unlock its lucrative child $3$ ($b_3 = 500$), and then fund branch $4$ ($a_4 = 400$) out of the resulting revenue. With $H_0 = 110$, the balance never drops below $0$.

### Example 2

**Input:**
```text
3
0 20 5
1 30 10
1 10 25
```

**Output:**
```text
30
```

**Explanation:** The optimal order is $1 \to 3 \to 2$. With $H_0 = 30$: after $1$ the balance is $30 - 20 + 5 = 15$; after $3$ it is $15 - 10 + 25 = 30$; after $2$ it is $30 - 30 + 10 = 10$. The order $1 \to 2 \to 3$ would require $45$.