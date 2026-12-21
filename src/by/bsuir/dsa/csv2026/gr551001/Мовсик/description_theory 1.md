## Analysis and mathematical proof

This is an impartial game with a normal completion rule (whoever can't walk loses), consisting of $N$ independent subgames (obelisks). By the Sprague—Grundy theorem, we can calculate the Grundy function $g(X)$ for each obelisk independently, and then find the XOR sum of all values.:

$$
S = g(A_1) + g(A_2) + ... + g(A_N)
$$

If S != 0, the first player (**Alice**) has a winning strategy, otherwise the second (**Bob**) has a winning strategy.

### Finding patterns for $g(X)$

Since $A_i$ reaches $10^{18}$, it is impossible to calculate $g(X)$ using ordinary dynamic programming. Let's calculate the first few values manually using the $\text{mex}$ function (the minimum non-negative integer missing from the set):

* $g(0) = 0$ (no moves)
* $g(1) = \text{mex}(\{g(0)\}) = \text{mex}(\{0\}) = 1$
* $g(2) = \text{mex}(\{g(1), g(1)\}) = \text{mex}(\{1\}) = 0$
* $g(3) = \text{mex}(\{g(2)\}) = \text{mex}(\{0\}) = 1$
* $g(4) = \text{mex}(\{g(3), g(2)\}) = \text{mex}(\{1, 0\}) = 2$
* $g(5) = \text{mex}(\{g(4)\}) = \text{mex}(\{2\}) = 0$
* $g(6) = \text{mex}(\{g(5), g(3)\}) = \text{mex}(\{0, 1\}) = 2$
* $g(7) = \text{mex}(\{g(6)\}) = \text{mex}(\{2\}) = 0$
* $g(8) = \text{mex}(\{g(7), g(4)\}) = \text{mex}(\{0, 2\}) = 1$

Hence, a strict recurrent pattern is derived for all $X\ge 4$:

1. **If $X$ is odd ($X\ge 5$):**
   The only available move leads to an even number of $X - 1$. By induction, it is easy to show that for any even $Y\ge4$, $g(Y)\in\{1, 2\}$ holds, which means $g(Y)\neq 0$. Therefore:
   $$
   g(X) = \text{mex}(\{g(X-1)\}) = 0
   $$

2. **If $X$ is even ($X\ge 4$):**
   We can move to the odd number $X - 1$ (where $g(X-1) = 0$) and to the number $X/2$. Means:
$$
   g(X) = \text{mex}(\{0, g(X / 2)\}) = \begin{cases} 1, & \text{if } g(X / 2) \neq 1 \\ 2, & \text{if } g(X / 2) = 1 \end{cases}
   $$

Thus, the value of the Grundy function for any number up to $10^{18}$ is calculated in just $\mathcal{O}(\log X)$ steps!