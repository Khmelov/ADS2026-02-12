# The Critical Cable of a Factory Network

At a factory, machines, sensors, controllers and switches form a network. Each cable connects two devices and carries data in both directions. Two devices are **connected** if one can be reached from the other through cables (possibly via other devices).

Sometimes a cable breaks: a forklift hits it, or it wears out inside a moving part of a machine. The budget covers a backup line for only **one** cable, and the engineer wants to protect the most dangerous one.

The **damage** of a cable break is the number of device pairs $\{a, b\}$, $a \ne b$, that were connected before the break and are no longer connected after it. Pairs are unordered: $\{a, b\}$ and $\{b, a\}$ are the same pair. Exactly one cable breaks.

Find the cable with the largest damage.

## Input

The first line contains two integers $N$ and $M$: the number of devices and the number of cables.

Each of the next $M$ lines contains two integers $u$ and $v$: the devices joined by the next cable. Cables are numbered from $1$ to $M$ in input order.

## Output

Print two integers $k$ and $p$ separated by a space: the number of the cable with the largest damage and that damage. If several cables qualify, choose the one with the smallest number.

If every cable break causes zero damage (including the case with no cables), print the single number `-1`.

## Constraints

- $1 \le N \le 2 \cdot 10^5$
- $0 \le M \le 2 \cdot 10^5$
- $1 \le u, v \le N$, $u \ne v$
- Two devices may be joined by several cables. These are different cables: if one breaks, the others keep working.
- The network is not necessarily connected: for example, workshops may have no link between them.

The damage may not fit into a 32-bit integer.

Time limit: 2 seconds. Memory limit: 256 MB.

## Examples

### Example 1

Input:

```
7 8
1 2
2 3
3 1
3 4
4 5
5 6
6 4
6 7
```

Output:

```
4 12
```

Breaking cable 4 (between devices 3 and 4) splits the network into $\{1,2,3\}$ and $\{4,5,6,7\}$, so $3 \cdot 4 = 12$ pairs are lost. Breaking cable 8 cuts off only device 7 and costs $6$ pairs. All other cables belong to rings, so their damage is $0$.

### Example 2

Input:

```
3 3
1 2
1 2
2 3
```

Output:

```
3 2
```

Devices 1 and 2 are joined by two cables, so losing either of them is harmless. Breaking cable 3 cuts device 3 off from the other two.