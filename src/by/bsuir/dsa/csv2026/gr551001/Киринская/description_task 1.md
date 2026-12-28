# Energy-Efficient Drone Routing

A logistics company is testing an autonomous delivery drone in a metropolis consisting of $N$ intersections (numbered from $1$ to $N$) and $M$ bidirectional air corridors connecting them. Flying through the $i$-th corridor connects intersections $u_i$ and $v_i$ and consumes $w_i$ units of battery charge.

Before takeoff, engineers loaded **$K$ single-use overdrive modules** into the drone's onboard computer. When traversing any air corridor, the drone may activate one overdrive module to completely eliminate the energy cost of that segment (reducing its cost from $w_i$ to $0$). Each module can be used at most once, and it is not mandatory to use all modules.

The drone starts at the base at intersection $1$ and must deliver a package to intersection $N$. Determine the minimum total battery charge required to reach the destination. If intersection $N$ is unreachable, output `-1`.

## Input Format

The first line contains three integers $N$, $M$, and $K$ ($2 \le N \le 5 \cdot 10^4$, $1 \le M \le 10^5$, $0 \le K \le 10$) — the number of intersections, air corridors, and overdrive modules, respectively.

The next $M$ lines each contain three integers $u_i, v_i, w_i$ ($1 \le u_i, v_i \le N$, $u_i \ne v_i$, $1 \le w_i \le 10^9$) — describing a bidirectional corridor. Multiple corridors may exist between the same pair of intersections.

## Output Format

Output a single integer — the minimum total energy consumption to travel from intersection $1$ to intersection $N$, or `-1` if no such path exists.

## Examples

### Example 1
**Input:**
```text
4 4 1
1 2 10
2 4 10
1 3 15
3 4 2
```
**Output:**
```text
2
```
*Explanation:* Without overdrive, the path $1 \to 3 \to 4$ costs $15 + 2 = 17$. By using the single overdrive module on segment $1 \to 3$, the drone spends $0 + 2 = 2$ units of energy.

### Example 2
**Input:**
```text
3 2 5
1 2 100
2 3 200
```
**Output:**
```text
0
```
*Explanation:* The drone has $5$ overdrive modules and only $2$ edges on the path, so both segments can be reduced to zero cost.