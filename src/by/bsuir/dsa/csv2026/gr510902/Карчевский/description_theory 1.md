## The game of Nim

There are several piles of stones. Two players take turns, and on each turn a player removes any positive number of stones from a single pile. The player who cannot move loses.

Let the pile sizes be $a_1, a_2, \ldots, a_n$. The value

$$
X = a_1 \oplus a_2 \oplus \ldots \oplus a_n
$$

is called the *Nim-sum*. We call positions with $X = 0$ *balanced*: they are losing for the player to move. This follows from two facts.

**From $X = 0$, every move leads to $X \ne 0$.** We change exactly one term, so the XOR has to change.

**From $X \ne 0$, there is a move to $X = 0$.** Take the highest set bit of $X$ and a pile $a_i$ that also has this bit set. Then $a_i \oplus X < a_i$, so we can leave exactly $a_i \oplus X$ stones in the pile.

## The allocation rule

Suppose a request asks for $k$ units from pool $i$, which currently holds $a_i$. Let's compute how much must be taken to restore the balance:

$$
g = a_i - (a_i \oplus X)
$$

| Situation | Amount granted |
|---|---|
| $a_i = 0$ | $0$ |
| $X = 0$ | $\min(k, a_i)$ |
| $X \ne 0$, $g \ge k$ | $k$ |
| $X \ne 0$, $0 < g < k$ | $g$ (request trimmed) |
| $X \ne 0$, $g \le 0$ | $0$ (rejected) |

The rows are checked from top to bottom. A request counts as approved if at least one unit is granted.

*Example:* the pools are $\{3, 4, 5\}$, so $X = 2$. A request asks for 3 units from the first pool: $g = 3 - (3 \oplus 2) = 2$. We grant 2, leaving $\{1, 4, 5\}$ with $X = 0$.

In the position $\{1, 2, 4\}$, however, nothing can be taken from the first pool: $X = 7$, $g = 1 - 6 < 0$.

## What to implement

The class `NimAllocator`:

* `NimAllocator(int[] initial)` stores its own copy of the array. It throws `IllegalArgumentException` if the array is `null` or contains negative numbers.
* `int nimSum()` returns the current Nim-sum.
* `int[] state()` returns a copy of the pools: modifying it must not affect the allocator.
* `Result submit(int i, int k)` processes a request according to the rule above. It throws `IndexOutOfBoundsException` for an invalid `i` and `IllegalArgumentException` for `k <= 0`.

The nested class `NimAllocator.Result` exposes its data through the methods `category()`, `requested()`, `granted()`, `approved()`, `nimBefore()`, `nimAfter()` and `reason()` (a text explanation of the decision).

## Limitations of the approach

It is important to understand that "balance" here is a mathematical metaphor, not social fairness. Describe the following in your report:

* the model knows nothing about clients, priorities or quotas;
* when $X = 0$, a single request can take an entire pool;
* when $X \ne 0$, some requests are rejected even though the resource is available.

### Bonus: the greedy client

Suppose at least one unit can currently be obtained from a pool. What is the smallest number of requests that is guaranteed to empty it, if nobody else intervenes in between?

"Solve" the problem and think about how to defend against such a client.