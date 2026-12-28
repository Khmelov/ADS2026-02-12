# Server Peak Load Monitoring

A server monitoring system collects load measurements at regular intervals. Administrators need to quickly find the maximum server load over a specified period. Individual measurements may also be updated.

Your task is to implement a system supporting two operations:

- `UPDATE i x` — replace the value at position `i` with `x`.
- `QUERY l r` — find the maximum value in the interval from `l` to `r`, inclusive.

A segment tree is recommended for efficient processing of a large number of operations.

## Input

The first line contains two integers `N` and `Q` — the number of measurements and the number of operations.

The second line contains `N` integers `a₁, a₂, ..., aₙ` — the server load measurements.

The next `Q` lines contain operations of type `UPDATE` or `QUERY` in the formats described above.

## Output

For each `QUERY` operation, print the maximum value in the specified interval. Each answer must be printed on a separate line.

## Constraints

- `1 ≤ N ≤ 2 · 10⁵`
- `1 ≤ Q ≤ 2 · 10⁵`
- `0 ≤ aᵢ, x ≤ 10⁹`
- `1 ≤ i ≤ N`
- `1 ≤ l ≤ r ≤ N`

Positions are indexed starting from 1. All values are integers. Each update affects all subsequent queries.