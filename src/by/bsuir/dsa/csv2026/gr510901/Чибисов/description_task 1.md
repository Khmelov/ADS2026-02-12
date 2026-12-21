# Critical Build Path

## Practical Scenario

Large projects are divided into modules linked by dependencies: if one module uses code from another, it cannot be compiled until the build of the latter is complete. Build systems (such as Gradle or Maven) compile independent modules in parallel.

From measurements of a previous build, the compilation time of each module is known. To understand whether build speed is bottlenecked by a lack of CPU cores or by an overly long dependency chain, the **critical path** is found — the minimum time for a full build under unlimited parallelism.

If a cycle arises in the dependencies (modules directly or indirectly depend on each other), the build is impossible.

When the number of modules is large, naive enumeration of all dependency chains without memoizing results works too slowly ($O(2^N)$), and a cycle causes the program to hang.


## Problem Statement

Given $N$ modules numbered from $1$ to $N$ and $M$ directed dependencies between them.
For each module $i$, its compilation time $t_i$ in milliseconds is known. A dependency $(u, v)$ means that module $v$ can start building only after the build of module $u$ finishes.

We assume that:
* Any number of independent modules can be built simultaneously.
* A module starts building immediately once all of its dependencies have been built.

It is required to determine the **critical path** — the minimum time (in milliseconds) for a full build of all $N$ modules.
If the build is impossible, output `-1`.


## Input Format

The first line contains two integers $N$ and $M$ — the number of modules and the number of dependencies, respectively.

The second line contains $N$ integers $t_1, t_2, \dots, t_N$ — the compilation time of each module in milliseconds.

The next $M$ lines contain two integers $u$ and $v$ each, meaning a dependency of module $v$ on module $u$. The input may contain duplicate dependencies, as well as dependencies of a module on itself.


## Output Format

A single integer — the minimum time for a full build in milliseconds, or `-1` if a full build is impossible.


## Constraints

* $1 \le N \le 10^5$
* $0 \le M \le 2 \cdot 10^5$
* $1 \le t_i \le 10^6$
* $1 \le u, v \le N$

It is guaranteed that the answer does not exceed $10^7$.


## Examples

### Example 1

**Input:**
```
5 4
10 20 50 15 40
1 2
1 3
2 4
3 4
```

**Output:**
```
75
```

**Explanation:** modules `1` and `5` start at $0$ ms (`1` finishes at $10$, `5` at $40$). After `1`, `2` (up to $10 + 20 = 30$) and `3` (up to $10 + 50 = 60$) proceed in parallel. Module `4` waits for both modules and finishes at $60 + 15 = 75$ ms.

### Example 2

**Input:**
```
4 4
10 20 30 40
1 2
2 3
3 1
2 4
```

**Output:**
```
-1
```

**Explanation:** modules `1`, `2`, and `3` form a cycle, so the build is impossible.