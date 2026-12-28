# Block-Based File Synchronization

The server has the old version of a file, and the sender has the new one. To send less data over the network, the server builds the new file from blocks in its own copy and bytes it receives directly. For each copied block, the sender transmits only its block number.

After bytes are inserted or deleted, an intact old block can shift and match a window at a different position.

## Copy rules

Split the old file from the beginning into non-overlapping blocks of $B$ bytes. Skip any tail shorter than $B$ bytes. Scan the new file from left to right.

1. If the next $B$ bytes exactly match a complete block from the old file, the sender references that block and advances by $B$ bytes. The same block can be referenced more than once.
2. If there is no match or fewer than $B$ bytes remain, the sender transmits the current byte directly and moves to the next byte.

Count how many bytes of the new file are sent directly. Block references do not count toward the answer.

## Input

The first line contains three integers $N$, $M$, and $B$. They give the old and new file sizes and the block length, all in bytes.

The next $N$ integers give the old file's bytes, followed by $M$ integers for the new file. Each file's bytes are listed in order. Spaces or line breaks separate the numbers. An empty file contributes no byte values.

- $0 \le N, M \le 200\,000$.
- $1 \le B \le 100\,000$. The block length may exceed either file size.
- Each byte is an integer from $0$ to $255$, inclusive.

## Output

Print one integer, the number of bytes sent directly. For an empty new file, the answer is $0$.

## Example

**Input**

```text
8 11 4
10 20 30 40 50 60 70 80
255 0 10 20 30 40 50 60 70 80 7
```

**Output**

```text
3
```

The first two bytes, `255 0`, shifted both old blocks. The server can read `10 20 30 40` and then `50 60 70 80` from its copy. Only `255`, `0`, and the final byte `7` are sent directly.
