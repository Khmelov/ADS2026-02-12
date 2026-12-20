---
title: Arc-Length Parameterization and Newton's Method
---

When programming animations or object movement along a parametric curve $(x(t), y(t))$ for $t \in [0, 1]$, advancing the parameter $t$ uniformly almost never produces uniform motion in space. This happens because the speed magnitude $v(t) = \sqrt{(x'(t))^2 + (y'(t))^2}$ varies along the trajectory.

To make an object cover equal distances in equal time intervals, the trajectory must be reparameterized by arc length $s$:

$$s(t) = \int_0^t \sqrt{(x'(\tau))^2 + (y'(\tau))^2}\,d\tau$$

The total length of the curve is $L = s(1)$. When splitting the path into $K$ equal segments, step $i$ requires finding a parameter value $t_i \in [0, 1]$ such that the traveled distance equals $s_i = \frac{i}{K}L$.

## Newton's Method for Finding Parameter $t$

The problem reduces to finding the root of the nonlinear equation:

$$f(t) = s(t) - s_i = 0$$

The function $s(t)$ is monotonically increasing on $[0, 1]$ whenever $v(t) > 0$, and by the Fundamental Theorem of Calculus, its derivative is simply the instantaneous speed along the curve:

$$f'(t) = s'(t) = \sqrt{(x'(t))^2 + (y'(t))^2}$$

This allows us to apply **Newton's method**. Starting from an initial guess $t^{(0)} = \frac{i}{K}$, each iteration refines the estimate via:

$$t^{(n+1)} = t^{(n)} - \frac{s(t^{(n)}) - s_i}{\sqrt{(x'(t^{(n)}))^2 + (y'(t^{(n)}))^2}}$$

Iterations stop once $|t^{(n+1)} - t^{(n)}| < \varepsilon$. Due to the quadratic convergence of Newton's method, the target precision is typically reached within a handful of iterations.

## Numerical Integration and Edge Cases

For cubic polynomial curves, the integrand $\sqrt{(x'(\tau))^2 + (y'(\tau))^2}$ generally has no closed-form elementary antiderivative, so $s(t)$ must be evaluated numerically—for example, using **composite Simpson's rule** over $M$ equal subintervals ($M$ even):

$$\int_0^t v(\tau)\,d\tau \approx \frac{h}{3}\left(v(0) + v(t) + 4\sum_{j=1}^{M/2} v((2j-1)h) + 2\sum_{j=1}^{M/2 - 1} v(2jh)\right), \quad h = \frac{t}{M}$$

**Implementation notes:**
- **Stationary points ($v(t) \approx 0$):** At cusps or stationary points, $f'(t)$ can approach zero. To prevent division by zero or overshooting outside $[0, 1]$, guard against small $|f'(t)|$ and clamp iterates to $[0, 1]$ (falling back to a bisection step if needed).
- **Complexity:** If each integral evaluation takes $O(M)$ operations and Newton's method converges in $I$ iterations ($I \ll 100$), the total time complexity for $K$ points is $O(K \cdot I \cdot M)$ with $O(1)$ auxiliary memory.