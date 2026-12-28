# Telemetry Batch Flushing

An agent ships telemetry records in frames, preserving arrival order. A frame
packs consecutive records into one message.

Frame cost: fixed $c$ (header) plus $\frac{t(t+1)}{2}$ for $t$ records (the
offset table grows quadratically). Two limits:

* at most $M$ records;
* total weight $\sum a_i \le K$.

At $N = 2 \cdot 10^5$, exhaustive search ($\approx 4 \cdot 10^{10}$ transitions)
is infeasible. Compute the minimum cost in $O(N \log N)$ time and $O(N)$ memory.

**Formal statement.** Split stream $a_1, \dots, a_N$ into consecutive segments
$[l, r]$. A segment is admissible if $r-l+1 \le M$ and $\sum_{i=l}^{r} a_i \le K$.
Cost: $c + \frac{(r-l+1)(r-l+2)}{2}$. Minimize the sum over all admissible splits.
If $a_i > K$ for any $i$, answer $-1$.

**Input.** First line: $N\ M\ K\ c$. Second: $a_1 \ldots a_N$.

**Output.** One integer — minimum cost or $-1$.

**Constraints:** $1 \le N \le 2\cdot 10^5$, $1 \le M, K, c \le 10^9$,
$1 \le a_i \le 10^9$. Answer $\le 2\cdot 10^{14}$ (64-bit signed integer
required). All prefix sums use 64-bit arithmetic. Input is well formed.

**Example.** $N=6, M=4, K=10, c=3$, weights $5,7,4,6,3,2$. Optimal split:
$[5],[7],[4,6],[3,2]$ → $(3{+}1)+(3{+}1)+(3{+}3)+(3{+}3) = 20$. Five frames cost
$22$. Three frames are impossible (payload exceeds $K$). Diagram:
`img/telemetry_batching.png`.
