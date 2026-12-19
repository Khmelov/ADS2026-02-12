# University walkways

BSUIR has n buildings numbered from 1 to n and m passages between them. Every passage can be used in both directions. There may be several passages between the same pair of buildings. There are no loops. The campus may be disconnected.

A passage is called critical if closing it makes some buildings that were reachable from each other become unreachable. In other words, the number of connected components increases.
Find all critical passages.

## Input Format

The first line contains two integers n and m - the number of buildings and the number of passages.

Each of the next m lines contains two integers $u_i$ and $v_i$ - the buildings connected by the i-th passage.

## Output Format

Print the indices of the critical passages in increasing order, separated by spaces. The index of a passage is its position in the input (numbered from 1). If k = 0, print an empty line.

## Example

**Input**
```
6 7
1 2
2 3
3 1
3 4
4 5
5 6
5 6
```

**Output**
```
2
4 5
```