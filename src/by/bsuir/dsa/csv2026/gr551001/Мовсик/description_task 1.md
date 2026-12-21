# The Runic Inscriptions of the Ancient Obelisk

## Legend

While exploring an abandoned temple, Alice and Bob discovered a hall in which **N stone obelisks** are arranged in a semicircle. A magical number glows on each of them: the number $A_i$ is carved on the `i`-th obelisk.

The inscription at the entrance states that the treasures of the hall will go to the one who extinguishes the last rune. Alice and Bob decide to play for this right.

## Rules of the Game

Players take turns, with **Alice** going first. In one turn, a player selects **exactly one** obelisk with a number $X > 0$ and applies one of two spells to it:

| Spell | Condition | Result |
|---|---|---|
| **Reduction** | $X > 0$ | $X \to X - 1$ |
| **Division** | $X > 0$ and $X$ is even | $X \to X / 2$ |

The player who **cannot make a move** (all obelisks have zeros) **loses**.

## Task

Determine who will win if both players play **optimally**.

## Input format

- The first line contains an integer $N$ — the number of obelisks.
- In the second line, there are $N$ integers $A_1, A_2, \ldots, A_N$.

## Output format

Output `Alice` if Alice wins, or `Bob` if Bob wins.

## Constraints

- $1 \le N \le 10^5$
- $1 \le A_i \le 10^{18}$
- Time limit: **2 seconds**
- Memory limit: **256 MB**

## Examples

### Example 1

**Input**
```

1 2 3
```
**Output**
```
Bob
```

### Example 2

**Input**
```
2
4 5
```
**Output**
```
Alice
```

### Example 3

**Input**
```

6 8 10
```
**Output**
```
Alice
```

## Note

The numbers $A_i$ may not fit into a 32‑bit type. Use 64‑bit integers (for example, `long long` in C++).