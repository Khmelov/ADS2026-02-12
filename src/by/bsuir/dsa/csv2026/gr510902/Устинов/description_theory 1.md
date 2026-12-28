### Asymptotics

**Definition.** An algorithm runs in $O(f(n))$ time if there is a constant $C > 0$ such that for all sufficiently large $n$ the number of operations is at most $C \cdot f(n)$. Constants and lower-order terms do not matter: $100n + 5 = O(n)$.

For example, a single pass over an array of size $n$ takes $O(n)$ operations, while a double loop over all pairs takes $O(n^2)$:

$$
\sum_{i=1}^{n} \sum_{j=1}^{n} 1 = n^2 = O(n^2).
$$

For $n = 10^6$ the difference between complexity classes becomes critical:

- $O(n)$ — about $10^6$ operations, a fraction of a second;
- $O(n \log n)$ — about $2 \cdot 10^7$ operations, still fast;
- $O(n^2)$ — $10^{12}$ operations, hours.

**Problem.** Given an array of $n$ identifiers, how many entries have an identifier that has already appeared earlier in the array?

### How to Solve It in $O(n \log n)$ or $O(n)$

**Sorting.** Sort the array. Equal identifiers become adjacent, so it is enough to scan neighboring elements and count matches. Sorting takes $O(n \log n)$, the scan takes $O(n)$, total $O(n \log n)$. Extra memory: $O(1)$.

**Hash set.** Maintain a set of identifiers seen so far. For each element, check whether it is in the set: if yes, increment the answer; otherwise insert it. On average, each lookup and insertion takes $O(1)$, total $O(n)$. Extra memory: $O(n)$.

**Naive solution.** For each element, scan all previous ones:

$$
\sum_{i=1}^{n} (i - 1) = \frac{n(n-1)}{2} = O(n^2),
$$

which for $n = 10^6$ is about $5 \cdot 10^{11}$ operations and will not pass the time limit.