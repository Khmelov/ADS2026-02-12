# Build Cache Download Volume

A team is sizing the local cache on a continuous integration server. Each build requests the same package versions in the same order. The cache persists across builds. Given the request log for one build, an engineer needs to estimate how many bytes the server will download from the package repository over the entire series.

Packages vary in size. Making room for one package may require several evictions. Scanning the entire cache for the least recent access on every eviction can take hundreds of millions of comparisons over a long series of builds.

## Task

There are $N$ packages numbered from $1$ to $N$. Package $i$ has a fixed size of $s_i$ bytes. The cache starts empty and can hold at most $C$ bytes, with at most one copy of each package. Metadata takes up no space.

Run $R$ consecutive builds. Each build processes the same $Q$ requests $a_1,\ldots,a_Q$ in order. Apply the following rules to each request for package $i$.

1. If the package is in the cache, mark it as the most recently used package. Download nothing.
2. Otherwise, download all $s_i$ bytes. If $s_i>C$, pass the package directly to the build and leave both the contents and the order of the cache unchanged.
3. If the downloaded package fits in an empty cache, evict the least recently used package repeatedly while fewer than $s_i$ bytes are free. Then insert the downloaded package as the most recently used one.

Count only downloaded package bytes. All requests succeed. Both the cached packages and their access order persist across builds.

## Input

- The first line contains four integers $N$, $Q$, $R$ and $C$.
- The second line contains $N$ integers $s_1,\ldots,s_N$ in package number order.
- The third line contains $Q$ integers $a_1,\ldots,a_Q$. Package numbers may repeat. Some packages may never be requested.

## Output

Print one integer, the total number of bytes downloaded over all $R$ builds. Count each repeated download in full. No rounding is required.

## Constraints

- $1 \le N,Q \le 3000$
- $1 \le R \le 100$
- $0 \le C \le 10^{12}$
- $1 \le s_i \le 10^{12}$
- $1 \le a_j \le N$

Use 64-bit integers for byte counts and the answer.

## Example 1

**Input**

```text
4 7 2 7
4 3 2 9
1 2 1 3 4 1 2
```

**Output**

```text
35
```

After requests $1,2,1$, package $2$ was last accessed before package $1$. The server therefore evicts package $2$ to store package $3$. Package $4$ takes $9$ bytes and bypasses the cache. The next request for package $1$ is a hit. Finally, the server downloads package $2$ again and evicts package $3$.

The first build downloads $4+3+2+9+3=21$ bytes. Packages $1$ and $2$ are still cached when the second build begins. Only packages $3,4,2$ need to be downloaded, adding $2+9+3=14$ bytes. The total is $21+14=35$ bytes.

## Example 2

**Input**

```text
1 1 1 0
1
1
```

**Output**

```text
1
```

With zero cache capacity, the server downloads the single byte and passes it directly to the build.
