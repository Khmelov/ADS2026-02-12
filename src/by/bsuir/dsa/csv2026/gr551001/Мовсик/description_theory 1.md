# Mathematical Justification

## 1. Introduction to the Nim Game

The game is **impartial** (both players have the same moves available), **finite** (each move reduces one of the numbers), and the player who cannot make a move loses. Each obelisk forms an independent subgame, so the **Sprague–Grundy theorem** applies:

$$
S = g(A_1) \oplus g(A_2) \oplus \ldots \oplus g(A_N),
$$

where $\oplus$ denotes the bitwise exclusive “or” (XOR).

- If $S \ne 0$, **Alice** wins..
- If $S = 0$, **Bob** wins.

.The Grundy function is equal to the minimum non-negative integer that is not among the values of positions achievable in one move:

$$
g(X) = \text{mex}\{\, g(Y) \mid X \to Y \,\}, \qquad g(0) = 0.
$$

## 2. Initial values

| $X$ | Available moves | $g$ values after a move | $g(X)$ |
|---|---|---|---|
| 0 | no | $\varnothing$ | **0** |
| 1 | 0 | $\{0\}$ | **1** |
| 2 | 1 | $\{1\}$ | **0** |
| 3 | 2 | $\{0\}$ | **1** |
| 4 | 3, 2 | $\{1, 0\}$ | **2** |

## 3. General case ($X \ge 5$)

**Statement.** For all $X \ge 5$:

$$
g(X) =
\begin{cases}
0, & X \text{ is odd}, \\
1, & X \text{ is even and } g(X/2) \ne 1, \\
2, & X \text{ is even and } g(X/2) = 1.
\end{cases}
$$

**Proof:** We will proceed by induction on $X$. Note that $g(4) = 2$.

**Case 1: $X$ is odd.** The only possible move is to $X - 1$. This is an even number not less than 4. By the base case (for $X - 1 = 4$) or by the induction assumption, $g(X-1) \in \{1, 2\}$. Therefore, there is no zero among the achievable values:

$$
g(X) = \text{mex}\{g(X-1)\} = 0.
$$

**Case 2: $X$ is even.** Here, $X \ge 6$, and moves to $X - 1$ and $X / 2$ are possible. The number $X - 1$ is odd and not less than 5, so $g(X-1) = 0$. Therefore,

$$
g(X) = \text{mex}\{0,\; g(X/2)\}.
$$

If $g(X/2) = 1$, then $g(X) = 2$. Otherwise, there is no unit in the set, and $g(X) = 1$. The statement is proven. $\blacksquare$

## 4. Algorithm complexity

For $X \le 4$, the answer is taken from the table; for odd $X \ge 5$, it is immediately equal to zero. For even $X \ge 6$, a recursive transition to $X / 2$ is performed, i.e., the argument is halved each time.

- Time to compute one value: $\mathcal{O}(\log X)$.
- Total time: $\mathcal{O}(N \log A_{\max})$.
- Additional memory: $\mathcal{O}(\log A_{\max})$ for the recursion stack.

For $N = 10^5$ and $A_i \le 10^{18}$, this is no more than $6 \cdot 10^6$ steps.