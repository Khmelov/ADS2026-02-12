# User Digital Profile Merging

An analytics and anti-fraud service links scattered user identifiers (device fingerprints, session tokens, account hashes) into unified digital profiles. Each tracked identifier is numbered from $1$ to $N$. In real time, the service processes a stream of $Q$ commands: link two identifiers into a single profile, check whether two identifiers belong to the same profile, or query the current size of the profile containing a given identifier.

If identifiers are maintained as a graph and a traversal (`BFS` or `DFS`) is run on every check or profile-size query, worst-case runtime reaches $O(N \cdot Q)$ operations for $N, Q \le 200\,000$, causing latency spikes and timeouts under load. You need to process the command stream efficiently and output the answers to all queries.

## Problem Statement

Initially, each identifier $x \in \{1, 2, \dots, N\}$ forms its own profile of size $1$. Commands are processed sequentially:

- `LINK u v` — merges the profiles containing identifiers `u` and `v`. If `u` and `v` already belong to the same profile, nothing changes and `0` is printed; otherwise, the profiles are merged and `1` is printed.
- `CHECK u v` — checks whether `u` and `v` belong to the same profile. Prints `1` if they do, and `0` otherwise.
- `SIZE u` — prints the number of identifiers in the profile containing `u`.

*(Assumptions: profile connectivity is symmetric and transitive — if $A$ is linked with $B$ and $B$ is linked with $C$, then $A$ and $C$ belong to the same profile; internal ordering within a profile does not matter.)*

## Input Format

The first line contains two integers $N$ and $Q$ — the number of identifiers and the number of commands.

Each of the next $Q$ lines describes one command in one of three formats:
- `LINK u v`
- `CHECK u v`
- `SIZE u`

## Output Format

For each `LINK`, `CHECK`, and `SIZE` command, output a single integer on its own line in the order the commands appear.

## Constraints

- $1 \le N \le 200\,000$
- $1 \le Q \le 200\,000$
- $1 \le u, v \le N$
- There is at least one command in the input ($Q \ge 1$).

## Example

**Input**

```text
6 8
LINK 1 2
LINK 2 3
CHECK 1 3
CHECK 1 4
SIZE 3
LINK 1 3
LINK 4 5
SIZE 4
```

**Output**

```text
1
1
1
0
3
0
1
2
```

### Example Explanation

1. `LINK 1 2` merges $\{1\}$ and $\{2\}$ into $\{1, 2\}$ (outputs `1`).
2. `LINK 2 3` merges $\{1, 2\}$ and $\{3\}$ into $\{1, 2, 3\}$ (outputs `1`).
3. `CHECK 1 3` outputs `1` (same profile); `CHECK 1 4` outputs `0` (different profiles).
4. `SIZE 3` outputs `3` (the size of $\{1, 2, 3\}$).
5. `LINK 1 3` is a no-op since `1` and `3` are already connected (outputs `0`).
6. `LINK 4 5` merges $\{4\}$ and $\{5\}$ into $\{4, 5\}$ (outputs `1`), and `SIZE 4` outputs `2`.
