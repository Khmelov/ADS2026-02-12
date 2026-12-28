# Space Reclaimed by Deleting Backups

A service stores $N$ backups in chronological order. Each backup contains references to data blocks. A block occupies disk space only once, even if several backups reference it or it occurs multiple times within a single backup.

An administrator is comparing $Q$ cleanup options. For each option $[L,R]$, determine how many bytes would be reclaimed by deleting backups $L$ through $R$, inclusive. A block is reclaimed when no remaining backup references it. Count only the sizes of the blocks.

Queries are independent. Each starts from the original storage state. Scanning all references for every option is too slow for large datasets.

## Input

- The first line contains $N$, $B$, and $Q$, the numbers of backups, distinct blocks, and queries.
- The second line contains the block sizes $s_1,\ldots,s_B$ in bytes.
- The next $N$ lines describe the backups. The line for backup $i$ contains the number of references $k_i$, followed by $k_i$ block IDs from $1$ to $B$ in any order. Repetitions are allowed. A single zero denotes an empty backup. Every block appears at least once across all backups.
- Each of the next $Q$ lines contains two integers $L$ and $R$. Backup numbering starts at $1$.

## Output

For each query in input order, print the number of bytes reclaimed on a separate line. Print $0$ if no space is reclaimed.

## Constraints

All numbers are integers.

- $1 \le N,B,Q \le 2 \cdot 10^5$
- $1 \le s_j \le 10^9$
- $k_i \ge 0$, $M = \sum_{i=1}^{N} k_i \le 4 \cdot 10^5$
- $1 \le L \le R \le N$

## Example

### Input

```
3 5 5
100 200 300 400 500
3 1 2 3
3 2 3 4
3 3 4 5
1 2
2 2
1 1
2 3
1 3
```

### Output

```
300
0
100
900
1500
```

### Explanation

Deleting backups $1$ and $2$ leaves backup $3$. It references blocks $3,4,5$, so only blocks $1$ and $2$ are reclaimed, freeing $100+200=300$ bytes. Deleting backup $2$ alone frees no space. Deleting all backups frees $1500$ bytes.