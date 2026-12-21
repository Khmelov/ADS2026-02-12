# Minimum-Cost Bitmask Disjointing

## Problem Statement

In a hardware resource allocation system, two independent controllers specify their target configurations as non-negative integers $x$ and $y$. Each $b$-th bit in the binary representation corresponds to allocating channel $b$ with weight $2^b$.

A hardware constraint forbids assigning the same channel to both controllers simultaneously: the final configurations $p$ and $q$ must share no common set bits, meaning

$$
p \mathbin{\&} q = 0
$$

where $\&$ denotes the bitwise AND operation. At the same time, the total deviation of the adjusted configurations from the original ones must be as small as possible. Find two non-negative integers $p$ and $q$ satisfying $p \mathbin{\&} q = 0$ that minimize

$$
|x - p| + |y - q|
$$

A naive brute-force search over all valid pairs $(p, q)$ takes up to $O(4^{30})$ operations and is completely infeasible. A simple greedy heuristic that merely strips conflicting bits from one number ($p = x \mathbin{\&} \sim y$, $q = y$) yields cost $x \mathbin{\&} y$ and is often far from optimal:

- for $x = 7$ ($111_2$) and $y = 7$ ($111_2$), the heuristic produces $(0, 7)$ with cost $7$, whereas $(7, 8)$ ($0111_2$ and $1000_2$) is disjoint and achieves $|7 - 7| + |7 - 8| = 1$;
- for $x = 123$ ($001111011_2$) and $y = 321$ ($101000001_2$), the heuristic gives cost $123 \mathbin{\&} 321 = 65$, whereas $(128, 321)$ achieves $|123 - 128| + |321 - 321| = 5$.

Design an exact algorithm that processes up to $10^4$ test cases in $O(\log \max(x, y))$ time per test case.

## Input

Each test contains multiple independent test cases.

- The first line contains a single integer $t$ — the number of test cases.
- Each of the next $t$ lines contains two space-separated integers $x$ and $y$.

### Constraints

- $1 \le t \le 10^4$
- $0 \le x, y < 2^{30}$ (i.e., $0 \le x, y \le 1\,073\,741\,823$)
- Both output values $p$ and $q$ must be non-negative integers: $p \ge 0$, $q \ge 0$.

## Output

For each of the $t$ test cases, output on a separate line two space-separated non-negative integers $p$ and $q$ such that $p \mathbin{\&} q = 0$ and $|x - p| + |y - q|$ is minimized.

If multiple optimal pairs $(p, q)$ achieve the same minimum value of $|x - p| + |y - q|$, you may output **any** of them.

It can be proven that under the problem constraints, every valid optimal solution satisfies

$$
\max(p, q) < 2^{31}
$$

Note that $p$ or $q$ can reach $2^{30} = 1\,073\,741\,824$ (for instance, when $x = y = 2^{30} - 1$), so using a 64-bit integer type (`long`) is recommended for intermediate bit shifts and differences.

## Example

**Input**

```text
6
0 0
1 1
3 6
7 11
4 4
123 321
```

**Output**

```text
0 0
1 0
3 4
7 8
4 3
128 321
```

### Example Explanation

1. $x = 0, y = 0$: no conflict exists, $0 \mathbin{\&} 0 = 0$, minimum distance is $0$.
2. $x = 1\,(1_2), y = 1\,(1_2)$: the pair $(1, 0)$ satisfies $1 \mathbin{\&} 0 = 0$ with distance $|1 - 1| + |1 - 0| = 1$ ($(0, 1)$, $(1, 2)$, and $(2, 1)$ are also optimal).
3. $x = 3\,(011_2), y = 6\,(110_2)$: the pair $(3, 4)$ ($011_2$ and $100_2$) satisfies $3 \mathbin{\&} 4 = 0$ with distance $0 + 2 = 2$ ($(3, 8)$ and $(1, 6)$ are also optimal).
4. $x = 7\,(0111_2), y = 11\,(1011_2)$: the pair $(7, 8)$ ($0111_2$ and $1000_2$) satisfies $7 \mathbin{\&} 8 = 0$ with distance $0 + 3 = 3$ ($(4, 11)$ and $(6, 9)$ are also optimal).
5. $x = 4\,(100_2), y = 4\,(100_2)$: clearing the conflict bit $k = 2$ in $y$ and filling lower bits with ones gives $(4, 3)$ ($100_2$ and $011_2$) with distance $1$.
6. $x = 123\,(001111011_2), y = 321\,(101000001_2)$: carrying into the free higher bit $j = 7$ produces $p = 128\,(010000000_2)$ and $q = 321$, with $128 \mathbin{\&} 321 = 0$ and minimum distance $|123 - 128| = 5$.
