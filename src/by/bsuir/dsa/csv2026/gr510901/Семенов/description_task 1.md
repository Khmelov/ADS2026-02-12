Modules are numbered from $1$ to $N$. A record $u$ $v$ means that module $v$ cannot start until module $u$ has finished. The build requires the target $T$ and all its direct and transitive prerequisites. Other modules are ignored.

No results are available at time $0$. Building module $v$ takes $d_v$ milliseconds without interruption. Each required module is built once, and all its dependents can share the result. There are enough workers to start all ready modules simultaneously. Starting a job and transferring results take no time. A module may start at the exact moment its last prerequisite finishes.

Find the earliest completion time of $T$ or determine that it cannot be built. Enumerating all dependency paths may take exponential time because paths can repeatedly split and merge.

## Input

The first line contains three integers $N$, $M$, $T$, the number of modules, the number of dependency records and the target ID. The second line contains $N$ integers $d_1,\ldots,d_N$. Each of the next $M$ lines contains a pair of integers $u$ $v$. Integers on the same line are separated by spaces.

## Constraints

- $1 \le N \le 200\,000$, $0 \le M \le 300\,000$.
- $1 \le T,u,v \le N$, $1 \le d_v \le 10^9$.
- Records may appear in any order. Duplicate records express the same requirement. Self-dependencies are allowed.
- Time limit $3$ seconds, memory limit $256$ MiB.

## Output

Print a single integer, the minimum time in milliseconds, or $-1$ if the required modules, including the target, contain a directed cycle. Cycles outside this set have no effect. If several paths yield the same completion time, print the number only once. The result can reach $2 \cdot 10^{14}$ ms.

## Example

**Input**

```text
6 6 5
3 8 4 2 5 7
1 3
2 3
1 4
3 5
4 5
6 6
```

**Output**

```text
17
```

Modules $1$ and $2$ start together. Module $4$ finishes at $3+2=5$ and module $3$ finishes at $\max(3,8)+4=12$. Module $5$ finishes at $\max(12,5)+5=17$. The self-loop at module $6$ does not block the release.
