# Resource Allocation Using the Nim-Sum

A system manages `n` resource pools numbered from `0` to `n − 1`. Pool `i` contains `a[i]` units. Each request `i k` asks the system to allocate up to `k` units from pool `i`.

Process the requests in the order they arrive. For each request, determine how many units the system allocates and the resulting nim-sum. Finally, report how many units remain in each pool.

## Allocation rules

The **nim-sum** `S` is the bitwise exclusive OR (XOR) of the current pool sizes. The symbol `⊕` denotes XOR.

```text
S = a[0] ⊕ a[1] ⊕ … ⊕ a[n − 1]
```

The system is balanced when `S = 0`.

Let `x = a[i]` be the number of units in the selected pool just before request `i k`. The system determines the number of units to allocate, `g`, as follows.

1. If the pool is empty (`x = 0`), then `g = 0`.
2. If the pool is nonempty and `S = 0`, then `g = min(k, x)`.
3. If the pool is nonempty and `S ≠ 0`, compute the target pool size `t = x ⊕ S`. Setting the pool size to `t` would make the nim-sum zero.
    - If `t ≥ x`, the system rejects the request and `g = 0`.
    - If `t < x`, the system allocates `g = min(k, x − t)` units. If the request is smaller than the amount needed to restore balance, the system allocates all `k` requested units.

After the allocation, pool `i` contains `x − g` units. All other pools remain unchanged. The system uses the updated pool sizes for the next request.

## Input

- The first line contains an integer `n`, the number of pools.
- The second line contains `n` nonnegative integers, the initial pool sizes in increasing order of pool index.
- The third line contains an integer `q`, the number of requests.
- Each of the next `q` lines contains two integers `i k`, the pool index and the number of units requested.

All input values fit in a signed 32-bit integer. The input satisfies `n ≥ 0`, `q ≥ 0`, `0 ≤ i < n`, and `k > 0`.

## Output

For each request, print two space-separated integers on a separate line giving the number of units allocated and the nim-sum **after** processing the request. If the system rejects the request, the first number is zero.

On the last line, print the remaining pool sizes in increasing order of pool index, separated by spaces. If there are no pools, print an empty line.

## Example 1

**Input**

```text
3
3 4 5
4
0 3
0 1
0 1
1 5
```

**Output**

```text
2 0
1 1
0 1
0 1
0 4 5
```

**Explanation**

Initially, `S = 3 ⊕ 4 ⊕ 5 = 2`.

| Request | Allocation decision | Remaining units by pool | New nim-sum |
| --- | --- | --- | --- |
| `0 3` | The target size is `3 ⊕ 2 = 1`, so the system allocates `3 − 1 = 2` units. | `1 4 5` | `0` |
| `0 1` | The system is balanced. It allocates the last unit from pool 0. | `0 4 5` | `1` |
| `0 1` | Pool 0 is empty. The system allocates 0 units. | `0 4 5` | `1` |
| `1 5` | The target size `4 ⊕ 1 = 5` exceeds the current size `4`. The system rejects the request. | `0 4 5` | `1` |

## Example 2

**Input**

```text
3
3 4 5
1
0 1
```

**Output**

```text
1 3
2 4 5
```

**Explanation**

As in the first example, restoring balance would require allocating 2 units from pool 0. The request asks for only 1 unit, so the system allocates 1 unit. The new nim-sum is `2 ⊕ 4 ⊕ 5 = 3`.

## Example 3

**Input**

```text
2
2 2
2
0 5
1 5
```

**Output**

```text
2 2
2 0
0 0
```

**Explanation**

Initially, `2 ⊕ 2 = 0`, so the system allocates both available units from pool 0 on the first request. On the second request, it allocates both units from pool 1 and restores balance.
