# Uniform Motion Along a Curved Trajectory

You need to program uniform motion of an object along a curve—such as a game character, a camera, or a UI element moving across the screen.

If you simply advance the parameter $t$ by a constant step over $[0, 1]$, the object moves unevenly: where the curve stretches or bends more, it speeds up, and where points are denser, it slows down. To keep the motion smooth and predictable, you need to parameterize position by arc length $s(t)$ so the object travels the same distance along the curve on every equal step.

Suppose the trajectory is given by a cubic curve for $t \in [0, 1]$:
$$x(t) = a_3 t^3 + a_2 t^2 + a_1 t + a_0, \quad y(t) = b_3 t^3 + b_2 t^2 + b_1 t + b_0$$

The arc length from the start of the trajectory up to $t$ is defined as:
$$s(t) = \int_0^t \sqrt{(x'(\tau))^2 + (y'(\tau))^2}\,d\tau$$
and the total curve length is $L = s(1)$.

Split the trajectory into $K$ equal arc-length segments so that for step $i \in \{0, 1, \dots, K\}$ the target arc length is $s_i = \frac{i}{K} L$. For each $s_i$, find $t_i \in [0, 1]$ such that $s(t_i) \approx s_i$ using **Newton's method**, and output the point coordinates $(x(t_i), y(t_i))$.

#### Input format
- The first line contains eight floating-point numbers: $a_3, a_2, a_1, a_0, b_3, b_2, b_1, b_0$ — the cubic curve coefficients.
- The second line contains an integer $K$ ($1 \le K \le 10^4$) — the number of equal steps along the curve.
- The third line contains a floating-point number $\varepsilon$ ($10^{-12} \le \varepsilon \le 10^{-3}$) — the stopping tolerance for Newton's method on the parameter update $|t_{n+1} - t_n| < \varepsilon$.

#### Output format
- Output $K + 1$ lines (for $i = 0, 1, \dots, K$).
- Each line must contain two floating-point numbers — coordinates $x(t_i)$ and $y(t_i)$ separated by a space, accurate to at least $10^{-6}$ (6 decimal places recommended).

#### Constraints and assumptions
- Coefficient magnitudes do not exceed $10^3$; total arc length $L > 0$.
- Compute $s(t)$ using composite Simpson's rule (or another reliable numerical quadrature with enough subdivisions so integration error does not prevent reaching the target accuracy).
- Use $t_0 = \frac{i}{K}$ as the initial guess for step $i$ (for $i = 0$, $t_0 = 0$; for $i = K$, $t_K = 1$). Clamp $t$ to $[0, 1]$ on each Newton iteration and stop when $|t_{n+1} - t_n| < \varepsilon$ or after at most $100$ iterations.

#### Example

**Input:**
0 0 1 0 0 0 0 0
4
1e-7

**Output:**
0.000000 0.000000
0.250000 0.000000
0.500000 0.000000
0.750000 0.000000
1.000000 0.000000