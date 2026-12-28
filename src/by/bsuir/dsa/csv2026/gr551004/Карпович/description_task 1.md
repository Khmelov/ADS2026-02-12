# Blackout Reserve

**Difficulty** · Medium

During a heat wave, the city opens a cooling center in a library. If the power grid goes down, rooftop solar panels and a battery must keep the fans and lights running. The city wants to estimate how much battery capacity it needs as the forecast changes.

You are given the hourly energy balance for the next `n` hours. The value `balance[i]` is the energy generated minus the energy consumed during hour `i`, in watt-hours.

At the beginning of each hypothetical outage, the battery is fully charged. During each hour of the outage:

- If the balance is positive, charge the battery by that amount, up to its capacity. Any surplus beyond the capacity is discarded.
- If the balance is negative, draw energy equal to its absolute value from the battery. The battery must have enough charge to cover the entire shortfall.
- If the balance is zero, the charge stays the same.

Process forecast updates and outage queries in order. For each query, find the **minimum battery capacity** that covers every hour from `l` through `r`, inclusive. Each query starts with a full battery and uses the current forecast.

## Input

The first line contains integers `n` and `q`, the number of hours and the number of operations.

The second line contains `n` integers `balance[1], ..., balance[n]`.

Each of the next `q` lines describes one operation:

- `1 i x` replaces the balance for hour `i` with `x`. This update affects later queries.
- `2 l r` asks for the minimum capacity, in watt-hours, for an outage from hour `l` through hour `r`.

## Output

Print one integer per query of type `2`, in input order. A capacity of `0` is allowed.

## Examples

### Example 1

**Input**

```text
7 5
3 -4 -2 5 -7 1 -3
2 1 7
2 2 4
1 4 8
2 1 7
2 5 6
```

**Output**

```text
10
6
9
7
```

With a capacity of `10`, the battery's charge after the seven hours is `10, 6, 4, 9, 2, 3, 0`. Hours `2` through `7` have a combined shortfall of `10`, so a smaller battery would fail. For hours `2` through `4`, a charge of `6` covers the first two hours until the panels recharge the battery.

After the update, hour `4` can fully refill a battery of capacity `9`. That is enough to cover the combined shortfall in hours `5` through `7`. In the final query, hour `5` alone requires `7` watt-hours before hour `6` can supply a surplus.

### Example 2

**Input**

```text
4 4
2 0 5 1
2 1 4
1 2 -4
2 2 2
2 3 4
```

**Output**

```text
0
4
0
```

Initially, the panels cover every hour. After the update, an outage during hour `2` alone requires `4` watt-hours. A separate outage during hours `3` and `4` still needs zero battery capacity.

## Constraints

- `1 ≤ n, q ≤ 200 000`
- `−1 000 000 000 ≤ balance[i], x ≤ 1 000 000 000`
- `1 ≤ i ≤ n` for an update
- `1 ≤ l ≤ r ≤ n` for a query
- Answers fit in a signed 64-bit integer.
