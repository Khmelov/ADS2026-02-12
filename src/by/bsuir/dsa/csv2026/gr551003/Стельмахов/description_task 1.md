# Consistent Hashing Ring

A distributed cache consists of several nodes. Keys are placed on a ring of $R$ positions $0, 1, \dots, R-1$. The ring holds tokens: each token has a position and belongs to one node, and a node may have several tokens (virtual nodes, which even out the load). A key belongs to the node whose token is met first when moving clockwise from the key's position, including the key's own position. If there are no tokens after the key's position, the movement continues from position $0$.

Operators add and remove tokens one by one. At any moment they need to know which node a key belongs to, and how many ring positions fall on a node in total over all its tokens: the second number shows load skew. If all tokens are rescanned every time, $2 \cdot 10^5$ operations take about $10^{10}$ steps. Each operation must be processed in $O(\log N)$.

## Formal statement

A token at position $p$ owns the positions $q+1, q+2, \dots, p$ modulo $R$, where $q$ is the position of the previous token counterclockwise (cyclically). The number of such positions is $(p - q) \bmod R$. If the token is the only one on the ring, it owns all $R$ positions. The load of a node is the sum of these numbers over all its tokens. A node with no tokens has load $0$.

Process the operations in order:

- `ADD name p` — place a token of node `name` at position $p$. The position is guaranteed to be free.
- `DEL p` — remove the token at position $p$. A token is guaranteed to be there.
- `OWNER k` — print the name of the node that key $k$ belongs to, or `NONE` if the ring has no tokens.
- `LOAD name` — print the load of node `name`. A node nothing is known about has load $0$.

The operations `ADD` and `DEL` print nothing.

## Input format

The first line contains integers $R$ and $Q$: the ring size and the number of operations.

Each of the next $Q$ lines contains one operation in the format above. A node name consists of lowercase Latin letters, digits and hyphens, with length from $1$ to $16$.

## Output format

For every `OWNER` and `LOAD` operation print the answer on a separate line, in the order of the operations in the input.

## Constraints

- $2 \le R \le 10^9$;
- $1 \le Q \le 2 \cdot 10^5$;
- $0 \le p, k \le R - 1$.

Time limit: 2 seconds. Memory limit: 256 MB.

## Examples

**Input**

```
100 10
ADD cache-a 10
ADD cache-b 60
ADD cache-a 85
LOAD cache-a
LOAD cache-b
OWNER 70
OWNER 95
DEL 60
LOAD cache-a
OWNER 40
```

**Output**

```
50
50
cache-a
cache-a
100
cache-a
```

**Explanation.** The ring has tokens 10, 60 and 85. Token 10 owns positions $86, \dots, 99, 0, \dots, 10$, which is $25$ of them; token 60 owns $11, \dots, 60$, which is $50$; token 85 owns $61, \dots, 85$, which is $25$. The load of `cache-a` is $25 + 25 = 50$, the load of `cache-b` is $50$. Key 70 belongs to token 85; key 95, past the last token, wraps through zero to token 10; both tokens belong to `cache-a`. After `DEL 60`, token 85 owns $11, \dots, 85$, which is $75$ positions, and the load of `cache-a` becomes $75 + 25 = 100$.

**Input**

```
100 6
ADD a 20
ADD b 70
OWNER 71
OWNER 20
LOAD a
LOAD b
```

**Output**

```
a
a
50
50
```

**Explanation.** Key 71 lies after the last token, so its owner is the first token, `a`. Key 20 sits exactly at the position of token `a` and belongs to it.