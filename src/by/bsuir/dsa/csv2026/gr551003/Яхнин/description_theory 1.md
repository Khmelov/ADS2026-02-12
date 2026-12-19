$p \mathbin{\&} q = 0$ means that in every bit, a $1$ can belong to at most one of the numbers.

If $x$ and $y$ both have $1$ in some bit (a conflict), then $p$ and $q$ cannot both keep it. Scan bits from most significant to least: before the first conflict, set $p = x$, $q = y$. At the conflict bit, choose which number to fix — either decrease it (clear the bit and fill lower bits with ones) or increase it (carry into the higher bit, clear lower bits), and pick the option minimizing $|x-p| + |y-q|$.

Complexity: $O(\log \max(x, y))$.