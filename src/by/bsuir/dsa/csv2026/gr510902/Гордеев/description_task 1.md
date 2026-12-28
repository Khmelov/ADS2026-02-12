# How Much Space Will Deleting Snapshots Free?

Deleting yesterday's backup would free $0$ bytes. Deleting today's backup would also free $0$ bytes. Could deleting both together free any space?

Yes. Each backup, or snapshot, contains references to data blocks. The service stores just one copy of each block. If only these two snapshots reference a block, deleting both is the only way to reclaim it.

An administrator selects a cleanup period on a calendar. To display an estimate instantly, the service evaluates $Q$ plans in advance. Each plan deletes all snapshots numbered $L$ through $R$, inclusive. Checking every block for every plan is too slow at scale.

For each plan, compute how many bytes the cleanup would free. A block is reclaimed if and only if **all** references to it come from snapshots being deleted. Count its size only once. Assume the input lists all references, all unused blocks are fully reclaimed, and metadata takes up no space.

Queries are independent. Each starts from the original repository.

## Input

The first line contains three integers $N$, $M$, and $Q$, the number of snapshots, distinct blocks, and queries, respectively. Snapshots are numbered from $1$ to $N$ in creation order.

The next $M$ lines describe one block each. The line for block $i$ has the form

$$
s_i\quad k_i\quad p_{i,1}\quad \ldots\quad p_{i,k_i}
$$

Here $s_i$ is the block size in bytes and $k_i$ is the number of references to the block. Each $p_{i,j}$ is the ID of the snapshot that holds the reference. IDs may repeat and appear in any order. Blocks on different lines are distinct even if their sizes match. A snapshot may be empty.

Each of the next $Q$ lines contains two integers $L$ and $R$. Queries may repeat.

## Output

Print $Q$ lines in input order. For each query, print one integer giving the number of bytes reclaimed. If no blocks are reclaimed, print $0$.

## Constraints

All input values are integers. Numbers on the same line are separated by spaces.

- $1 \le N,Q \le 2 \cdot 10^5$, $0 \le M \le 2 \cdot 10^5$.
- $1 \le s_i \le 10^9$, $k_i \ge 1$, $K = \sum_{i=1}^{M} k_i \le 4 \cdot 10^5$.
- $1 \le p_{i,j} \le N$, $1 \le L \le R \le N$.

If $M=0$, there are no block lines and $K=0$. An answer can be as large as $2 \cdot 10^{14}$ bytes. A signed 64-bit integer is sufficient for every sum.

## Example

### Input

```text
4 3 5
8000 3 3 2 2
3000 2 4 1
1000 1 4
2 2
3 3
2 3
3 4
1 4
```

### Output

```text
0
0
8000
1000
12000
```

### Explanation

Snapshot $2$ references the $8000$-byte block twice and snapshot $3$ references it once. Deleting either snapshot alone leaves the block in use. Deleting both reclaims it exactly once.

For $[3,4]$, snapshot $2$ still references the first block and snapshot $1$ still references the second. Only the third block is reclaimed. For $[1,4]$, all three blocks are reclaimed, freeing $8000+3000+1000=12000$ bytes.