# Critical Build Path

## Practical Context

Large projects are split into modules linked by dependencies: if one module uses code from another, it cannot be compiled until the latter finishes building. Modern build systems (such as Gradle, Maven, or Cargo) can build independent modules in parallel.

From measurements of a previous build, the compilation time of each module is known. To see whether build speed is bottlenecked by a lack of CPU cores or by an overly long dependency chain, developers find the **critical path** — the minimum total build time assuming unlimited parallelism.

If a cycle occurs in the dependencies (modules directly or indirectly depend on each other), the build is impossible.

When the number of modules is large, a naive enumeration of all dependency chains without memoizing results is far too slow, while a cycle causes the program to hang.


## Problem Statement

You are given $N$ modules numbered from $1$ to $N$ and $M$ directed dependencies between them.
For each module $i$, its compilation time $t_i$ in milliseconds is known.

Each dependency is given as a pair $(u, v)$ and means that module $v$ depends on module $u$.

Assume that:
* Any number of independent modules can be built simultaneously.
* A module starts building immediately once all of its dependencies have been built.

Find the minimum total time (in milliseconds) to build all $N$ modules.
If the build is impossible, output `-1`.


## Input Format

The first line contains two integers $N$ and $M$ — the number of modules and the number of dependencies, respectively.

The second line contains $N$ integers $t_1, t_2, \dots, t_N$ — the compilation time of each module in milliseconds.

The next $M$ lines each contain two integers $u$ and $v$ — a dependency meaning that module $v$ can start building only after module $u$ finishes building. The input may contain duplicate dependencies as well as self-dependencies.


## Output Format

A single integer — the minimum total build time in milliseconds, or `-1` if a full build is impossible.


## Constraints

* $1 \le N \le 100$
* $0 \le M \le 200$
* $1 \le t_i \le 10^9$
* $1 \le u, v \le N$

Use a 64-bit integer type (`long`), as the total time may exceed the limits of a 32-bit `int`.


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

**Explanation:** modules `1` and `5` start at $0$ ms (`1` finishes at $10$, `5` at $40$). After `1`, modules `2` (up to $10 + 20 = 30$) and `3` (up to $10 + 50 = 60$) run in parallel. Module `4` waits for both and finishes at $60 + 15 = 75$ ms.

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