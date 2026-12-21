# Point of Balance: Root Finding with the Bisection and Newton Methods

You are given a polynomial of degree $n$:

$$f(x) = a_n x^n + a_{n-1} x^{n-1} + \dots + a_1 x + a_0$$

and a segment $[l, r]$ such that $f(l)$ and $f(r)$ have opposite signs. It is guaranteed that $f'(x) \ne 0$ on this segment and that $f''(x)$ does not change sign on it.

Find the root of $f(x) = 0$ using two methods and compare the number of iterations.

## Requirements

**Bisection method.** While $(r - l)/2 > \varepsilon$, perform an iteration: compute $m = (l + r)/2$ and keep the half whose endpoints have opposite signs. If $f(m) = 0$, stop: the root is $m$. Otherwise, after the loop ends, the root is $(l + r)/2$.

**Newton's method.** If $f(r) \cdot f''(r) > 0$, take $x_0 = r$, otherwise $x_0 = l$. Compute

$$x_{k+1} = x_k - \frac{f(x_k)}{f'(x_k)}$$

until $|x_{k+1} - x_k| \le \varepsilon$. The root is $x_{k+1}$.

Evaluate $f$, $f'$ and $f''$ using Horner's scheme. Both methods start from the original segment. Library root-finding functions are not allowed.

## Input

1. An integer $n$ $(1 \le n \le 10)$.
2. $n + 1$ real coefficients $a_n, a_{n-1}, \dots, a_0$ $(|a_i| \le 1000,\ a_n \ne 0)$.
3. Two numbers $l$ and $r$ $(-100 \le l < r \le 100)$.
4. The precision $\varepsilon$ $(10^{-6} \le \varepsilon \le 10^{-2})$.

## Output

Two lines:

1. the root found by bisection and the number of iterations;
2. the root found by Newton's method and the number of iterations.

Print the roots with 6 digits after the decimal point.

## Example 1

Input:

```
3
1 0 -2 -5
2 3
0.000001
```

Output:

```
2.094552 19
2.094551 5
```

## Example 2

Input:

```
2
1 0 -2
1 2
0.0001
```

Output:

```
1.414246 13
1.414214 4
```