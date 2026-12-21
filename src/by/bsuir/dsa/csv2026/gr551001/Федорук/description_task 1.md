# Minimum Update Download Size

An update service is preparing an application release for a fleet of point-of-sale terminals. Some terminals were updated yesterday, while others have been offline for months. Before a technician visits the stores, the team needs to know how many bytes each terminal must download over the mobile network and which terminals cannot be updated using the package catalog.

The catalog contains delta packages. Each package converts one specific build into another. Several small packages can require fewer bytes in total than a direct update. All terminals share the same catalog, so searching the entire catalog separately for each device may take too long for a large fleet.

## Task

Build IDs range from $1$ to $N$. A package $(u,v,w)$ applies only to build $u$. The terminal downloads $w$ bytes and ends up running build $v$. The reverse transition requires a separate package. Build IDs do not indicate release order. The catalog may include rollback packages.

For each of the $Q$ terminals, find the minimum total number of bytes needed to update its installed build $s_i$ to the common target build $T$.

Only packages in the catalog are available. Each package must apply to the build produced by the preceding step. A package may be used repeatedly, and each use incurs its full download size. Terminals download packages independently. There is no caching. Ignore network protocol headers and installation time.

## Input

The first line contains four integers $N$, $M$, $Q$ and $T$ giving the number of builds, the number of packages, the number of terminals and the target build ID, respectively.

Each of the next $M$ lines contains three integers $u$, $v$ and $w$ giving the source build, the destination build and the package size in bytes. Packages appear in arbitrary order. Duplicate entries, different sizes for the same ordered pair of builds and packages with $u=v$ are allowed.

Each of the next $Q$ lines contains one integer $s_i$. Multiple terminals may run the same build.

## Output

Print $Q$ lines in query order. On line $i$, print one integer giving the minimum number of bytes for terminal $i$. Print $0$ if $s_i=T$ and $-1$ if no valid sequence exists. If several sequences tie, print their common total only once for that query. Omit the sequence itself.

## Constraints

- $1 \le N \le 10^5$
- $0 \le M \le 2 \cdot 10^5$
- $1 \le Q \le 10^5$
- $1 \le T, u, v, s_i \le N$
- $1 \le w \le 10^{10}$

Both a package size and a total can exceed the signed 32-bit integer range. A signed 64-bit integer suffices for the exact answer.

## Example 1

**Input**

```text
6 8 6 5
1 5 9000
1 3 2000
3 2 1000
2 5 3000
3 5 6000
2 3 1500
4 2 700
5 6 500
1
4
5
6
3
1
```

**Output**

```text
6000
3700
0
-1
4000
6000
```

The direct package from build $1$ costs $9000$ bytes. The sequence $1 \to 3 \to 2 \to 5$ needs only $2000 + 1000 + 3000 = 6000$ bytes. From build $4$, two packages suffice for a total of $700 + 3000 = 3700$ bytes. The package $5 \to 6$ cannot be used in reverse, so the answer for build $6$ is $-1$.

## Example 2

**Input**

```text
1 0 1 1
1
```

**Output**

```text
0
```

The device already runs the target build. It needs no packages.