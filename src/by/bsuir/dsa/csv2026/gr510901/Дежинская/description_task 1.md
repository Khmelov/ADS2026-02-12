# Blast Radius: Network Incident Postmortem

## Context

During an outage, network links between services "flap": they go down and come back up. Monitoring writes a log of these events, and during the analysis an engineer inserts checkpoints into it: how many services could still exchange data with service $v$ (its blast radius). The whole log is known in advance but has up to $2 \cdot 10^5$ records. A graph traversal per checkpoint takes $O(Q \cdot (N + Q))$ and is too slow, while a plain DSU cannot delete edges.

## Statement

There are $N$ services numbered $1..N$. A **link** is an undirected channel between two distinct services; $\{a, b\}$ and $\{b, a\}$ are the same link, and there is at most one link per pair. Initially all links are down.

The log consists of $Q$ records applied in order:

| Command | Description |
| :-: | :-- |
| `+ a b` | link $\{a, b\}$ came up (it was down before) |
| `- a b` | link $\{a, b\}$ went down (it was up before) |
| `? v` | checkpoint: print the number of services (including $v$) reachable from $v$ via links that are up at this moment, taking all previous records into account |

> A service with no active links forms a component of size one: the answer is `1`.

## Input format

The first line contains $N$ and $Q$. Each of the next $Q$ lines contains one of:

- `+ a b`, $1 \le a, b \le N$, $a \ne b$;
- `- a b`, $1 \le a, b \le N$, $a \ne b$;
- `? v`, $1 \le v \le N$.

The log is guaranteed to be valid. There is at least one checkpoint.

## Output format

For every record `? v` print on a separate line one integer — the blast radius of $v$. Answers are printed in the order of the records.

## Constraints

- $1 \le N, Q \le 2 \cdot 10^5$;
- every answer does not exceed $N$, so a 32-bit integer type is enough;
- time limit: **3 seconds**;
- memory limit: **256 MB**.

## Example

### Input

```text
6 12
+ 1 2
+ 2 3
? 1
+ 4 5
- 2 3
? 1
? 2
+ 3 4
+ 2 3
? 5
- 1 2
? 1
```

### Output

```text
3
2
2
5
1
```

### Explanation

| Checkpoint | Graph state | Answer |
| :-: | :-- | :-: |
| 1 | links $1\text{–}2$ and $2\text{–}3$ are up, the component is $\{1, 2, 3\}$ | 3 |
| 2, 3 | link $2\text{–}3$ is down, $1\text{–}2$ and $4\text{–}5$ remain, the component is $\{1, 2\}$ | 2 |
| 4 | after $3\text{–}4$ and $2\text{–}3$ come up, services $1..5$ form a chain | 5 |
| 5 | link $1\text{–}2$ is down, service $1$ is alone | 1 |