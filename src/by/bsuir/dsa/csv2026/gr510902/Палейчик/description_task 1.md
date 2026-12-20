# Game Engine Streaming Chunk Scheduler

In an open-world 3D game engine, level data is streamed in chunks. To prevent frame stutters, the scheduler must determine an optimal loading order for $N$ chunks (numbered $1$ to $N$) subject to $M$ directed dependencies $u \to v$ (chunk $u$ must be loaded **before** chunk $v$ can begin loading).

Each chunk $i$ has a priority $p_i$ (smaller $p_i$ means higher urgency). A chunk becomes ready once all of its prerequisites $u$ have been loaded. At each step, the scheduler selects the ready unloaded chunk with the minimum $p_i$, breaking ties by the smaller chunk index $i$.

If cyclic dependencies (including self-loops $u \to u$) prevent loading all $N$ chunks, the scheduler halts once no ready chunks remain.

## Input

The first line contains two integers $N$ and $M$ ($1 \le N \le 2 \cdot 10^5$, $0 \le M \le 2 \cdot 10^5$).

The second line contains $N$ integers $p_1, p_2, \dots, p_N$ ($1 \le p_i \le 10^9$) — the chunk priorities.

Each of the next $M$ lines contains two integers $u_j$ and $v_j$ ($1 \le u_j, v_j \le N$), representing a directed dependency $u_j \to v_j$. Parallel edges and self-loops are allowed.

## Output

If all $N$ chunks can be loaded, print `OK` on the first line, and $N$ space-separated integers on the second line — the chunk indices in loading order.

Otherwise, print `CYCLE` on the first line, and two space-separated integers on the second line — the number of loaded chunks and the sum of priorities $\sum p_i$ of all remaining unloaded chunks.

## Examples

**Input 1**
```text
5 5
30 10 20 10 5
1 3
2 3
2 4
3 5
4 5
```

**Output 1**
```text
OK
2 4 1 3 5
```

**Explanation 1:** Initially, chunks `1` ($p_1=30$) and `2` ($p_2=10$) are ready. Chunk `2` loads first, unlocking `4` ($p_4=10$). Between `1` and `4`, chunk `4` is chosen, followed by `1`, which then unlocks `3` and finally `5`.

**Input 2**
```text
4 4
100 50 200 300
1 2
2 3
3 4
4 2
```

**Output 2**
```text
CYCLE
1 550
```

**Explanation 2:** Only chunk `1` can be loaded; chunks `2, 3, 4` form a cycle with a total priority sum of $50 + 200 + 300 = 550$.