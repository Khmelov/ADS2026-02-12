## Root of an equation

A number $x^*$ is a root of the equation if $f(x^*) = 0$. Numerical methods build a sequence of approximations converging to $x^*$.

## Bisection method

If $f$ is continuous on $[l, r]$ and $f(l) \cdot f(r) < 0$, the segment contains a root (Bolzano's theorem). The segment is repeatedly halved. After $k$ iterations, the error of the midpoint is at most

$$|x_k - x^*| \le \frac{r - l}{2^{k+1}}$$

The number of iterations needed for precision $\varepsilon$ is

$$k = \max\left(0, \left\lceil \log_2 \frac{r - l}{\varepsilon} \right\rceil - 1\right)$$

Convergence is **linear** but guaranteed.

## Newton's method

The function is replaced by its tangent line at $x_k$. The point where the tangent crosses the $Ox$ axis is the next approximation:

$$x_{k+1} = x_k - \frac{f(x_k)}{f'(x_k)}$$

Near a simple root, convergence is **quadratic**:

$$e_{k+1} \approx \frac{f''(x^*)}{2 f'(x^*)} e_k^2, \quad e_k = x_k - x^*$$

If $f'$ and $f''$ keep their signs and $f(x_0) \cdot f''(x_0) > 0$, the approximations converge monotonically to the root.

## Horner's scheme

$$f(x) = (\dots((a_n x + a_{n-1}) x + a_{n-2}) x + \dots) x + a_0$$

Evaluation takes $O(n)$ operations.

## Complexity

| Method | Time | Memory |
|---|---|---|
| Bisection | $O\left(n \log \frac{r-l}{\varepsilon}\right)$ | $O(n)$ |
| Newton (near the root) | $O\left(n \log \log \frac{1}{\varepsilon}\right)$ | $O(n)$ |