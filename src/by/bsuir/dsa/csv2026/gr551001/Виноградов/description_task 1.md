# Remote File Read Optimization

Time limit: 2 seconds. Memory limit: 256 MB.

An analytics service reads independently decodable blocks of a binary file from remote object storage. Each read request has a fixed cost and a cost proportional to the amount of data transferred. The request size is limited by the buffer capacity.

There are $N$ required blocks. Block $i$ occupies the bytes of the half-open interval $[l_i,r_i)$, from $l_i$ through $r_i-1$ inclusive. Blocks are pairwise disjoint but may touch. They are given in arbitrary order.

A request reads a contiguous half-open interval $[x,y)$ with integer endpoints within the file, where $1\le y-x\le L$. Each read request has a fixed cost of $A$, regardless of the amount of data requested. Additionally, each byte read costs $B$. Reading gaps between blocks is allowed. Each required block must be fully contained in at least one request: reading a block in separate pieces is not allowed. Repeatedly read bytes are charged for each request. Request order does not matter, and other costs are ignored.

Find the minimum total request cost, or determine that retrieving all blocks is impossible.

## Input

The first line contains four integers $N,L,A,B$ ($1\le N\le 500000$, $1\le L,A,B\le 10^9$).

The next $N$ lines each contain two integers $l_i,r_i$ ($0\le l_i<r_i\le 10^9$). All blocks are guaranteed to lie within the file and to be pairwise disjoint.

## Output

Print one integer: the minimum total cost. If no solution exists, print `-1`.

## Example

Input:

```text
3 30 20 1
28 38
0 10
16 26
```

Output:

```text
72
```

## Explanation

Requests $[0,10)$ and $[16,38)$ cost $30$ and $42$, respectively. Their total cost is $72$. A single request cannot cover all three blocks because its length would have to be at least $38$, exceeding $L=30$.
