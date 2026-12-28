# Formula 1 Pit Stop Strategy

A Formula 1 race engineer is building a pit-wall telemetry module that computes the optimal pit stop strategy for a Grand Prix of $L$ laps. Because strategy must be recalculated in real time whenever weather radar updates arrive, an exponential $O(4^L)$ brute-force search is infeasible and a polynomial-time algorithm is required. Exact lap-by-lap weather telemetry is given as a string of length $L$ consisting of characters `D` (dry lap) and `W` (wet lap).

The team has four tyre compounds: three dry slicks (`Soft`, `Medium`, `Hard`) and one wet-weather compound (`Intermediate`). The supply of fresh sets for every available compound is unlimited. Each compound $c$ is defined by three integers:

* $b_c$ — base lap time on a fresh set (in milliseconds);
* $d_c$ — linear degradation per consecutive lap in a stint (in milliseconds): on the $k$-th consecutive lap of a stint ($k \ge 1$), the lap time excluding weather penalties is $b_c + (k - 1) \cdot d_c$;
* $m_c$ — maximum number of consecutive laps allowed on a single set ($m_c = 0$ means the compound is unavailable for this race).

## Race Rules and FIA Regulations

1. **Start and pit stops.** The car starts lap 1 on a fresh set of any legal compound with no pit penalty. Pit stops are only allowed between laps (mid-lap changes and zero-lap stints are prohibited). Changing tyres between laps (including replacing a worn set with a fresh set of the same compound) adds a pit stop loss of $P$ ms and resets the stint lap counter $k$ to $1$.
2. **Weather restrictions.**
    * Dry slicks (`Soft`, `Medium`, `Hard`) are prohibited on wet laps (`W`).
    * `Intermediate` tyres are allowed on any lap during a wet race (i.e., a race whose forecast contains at least one `W` lap), but every dry lap (`D`) driven on `Intermediate` incurs an additional overheating penalty of $H$ ms.
3. **Mandatory two-compound rule.**
    * In a completely dry race (no `W` laps in the forecast), `Intermediate` tyres are prohibited and the driver must use at least two **different** dry compounds (`Soft`, `Medium`, `Hard`).
    * If the race contains at least one wet lap (`W`), the mandatory two-dry-compound rule is waived.

Find the minimum total race time in milliseconds to complete all $L$ laps. If no legal strategy exists, output `-1`.

## Input Format

* The first line contains three integers: $L$ ($1 \le L \le 200$), $P$ ($0 \le P \le 10^9$), $H$ ($0 \le H \le 10^9$).
* The second line contains the weather string of length $L$ consisting of `D` and `W`.
* The next four lines each contain three integers $b_c, d_c, m_c$ ($1 \le b_c \le 10^9$, $0 \le d_c \le 10^7$, $0 \le m_c \le 200$) describing the compounds in the exact order: `Soft`, `Medium`, `Hard`, `Intermediate`.

## Output Format

Print a single integer — the minimum total race time in milliseconds, or `-1` if completing the race legally is impossible.

## Examples

### Example 1

**Input:**
```
6 20000 10000
DDDDDD
80000 2000 4
82000 1000 6
85000 500 6
90000 1000 6
```

**Output:**
```
515000
```

*Explanation:* In a dry race, at least two dry compounds are required. Running 3 laps on `Soft` ($80000 + 82000 + 84000 = 246000$), pitting ($20000$), and running 3 laps on `Medium` ($82000 + 83000 + 84000 = 249000$) yields $515000$ ms.

### Example 2

**Input:**
```
3 20000 5000
WDW
80000 1000 3
82000 500 3
85000 200 3
90000 1000 3
```

**Output:**
```
278000
```

*Explanation:* Staying out on a single set of `Intermediate` tyres through the dry lap costs $(90000 + 91000 + 92000) + 5000 = 278000$ ms, which is faster than making two pit stops.