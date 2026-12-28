# JVM Retained Memory Analysis

A Java web service keeps sessions in a cache. After users sign out, the heap still grows. An engineer suspects that the cache holds an expired session. How many bytes would become eligible for garbage collection if all strong references to that session were cleared?

The profiler supplies a simplified heap snapshot. Several objects can share a user profile, and references can form cycles. Checking every object separately by searching for a path from the roots can take $O(N(N+M))$ time. The snapshot may contain $200\,000$ objects.

## Task

Each vertex represents one object. An edge $u \to v$ means that $u$ holds a strong reference to $v$. A fixed set of objects serves as roots. An object is reachable if a directed path from any root leads to it. A path of length zero is allowed.

On a copy of the snapshot, remove every edge pointing to object $X$. Sum the sizes of the objects that were reachable before this change and are unreachable afterwards. Count each object once, including $X$ if it meets the same condition.

Only the listed references exist. Each size excludes referenced objects. The model estimates potentially reclaimable bytes. It does not modify the running program or determine whether clearing a reference is safe.

## Input

All values are decimal integers separated by whitespace.

- The first line contains $N$, $M$, $R$ and $X$, the number of objects, number of references, number of roots and ID of the suspect object, respectively.
- The second line contains $N$ sizes $s_1,\ldots,s_N$ in bytes, in object ID order.
- The third line contains $R$ distinct root IDs. Object $X$ is never a root.
- Each of the next $M$ lines contains two IDs $u$ and $v$ describing $u \to v$. Edges may appear in any order. Duplicate edges, self-loops, cycles and initially unreachable objects are allowed.

## Constraints

- $2 \le N \le 200\,000$, $0 \le M \le 500\,000$, $1 \le R < N$.
- All IDs are in $[1,N]$, and $1 \le s_i \le 10^9$.
- Time limit $3$ seconds. Memory limit $256$ MiB.

## Output

Print one integer, the total number of bytes. Print $0$ if no object loses reachability. The result may exceed the signed $32$-bit range.

## Example

**Input**

```text
6 5 2 3
20 30 50 100 500 200
1 2
1 3
3 4
4 5
3 6
2 6
```

**Output**

```text
650
```

![Before and after clearing the reference to session 3](img/heap_en.svg)

Cache $1$ and service $2$ are roots. Clearing $1 \to 3$ disconnects session $3$, cart $4$ and product list $5$. Profile $6$ remains reachable through $2 \to 6$. The total is $50+100+500=650$ bytes.
