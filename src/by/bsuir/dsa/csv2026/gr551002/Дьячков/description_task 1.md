# Rescue Network Restoration

After a severe flood, the communication system between the region's rescue centers has been partially destroyed. To coordinate rescue operations, information exchange between all centers must be restored.

The region has $N$ rescue centers. Before the flood, some pairs of centers were connected by communication lines, but after the disaster all of these lines were damaged. For each potential line, the cost of restoring it is known. A restored line provides two-way communication between its two centers.

The regional administration wants to restore the network at minimum cost so that information can be passed between any pair of centers, either directly or through other centers.

Find the minimum total cost of restoring the network. If it is impossible to make the network connected, print `-1`.

## Input

The first line contains two integers $N$ and $M$ — the number of rescue centers and the number of damaged communication lines.

Each of the next $M$ lines contains three integers $u$, $v$, $w$ — the centers connected by the line and the cost of restoring it.

## Output

Print a single integer — the minimum total restoration cost, or `-1` if it is impossible to connect all centers.

## Constraints

* $2 \leq N \leq 100\,000$;
* $1 \leq M \leq 200\,000$;
* $1 \leq u, v \leq N$, $u \neq v$;
* $1 \leq w \leq 10^9$.

There may be several lines between the same pair of centers.

## Example

**Input**

```
4 5
1 2 1
2 3 2
3 4 3
1 4 4
1 3 5
```

**Output**

```
6
```

## Note

It is enough to restore lines $1-2$, $2-3$, $3-4$ with costs $1 + 2 + 3 = 6$. The answer may not fit into a 32-bit type, use a 64-bit one.