# Batching Events Under Block-Based Billing

A service has accumulated $n$ analytics events in a local buffer and has to upload them to a cloud queue. Events are sent in batch requests. The provider does not charge per byte. It charges for every **started billing block** of $U$ bytes, separately for each request.

Each request consists of a service header of $H$ bytes and the event bodies. A request carrying events of total size $X$ bytes costs

$$\left\lceil \frac{H + X}{U} \right\rceil$$

billing units.

Rules for forming requests:

1. The order of events must be preserved: each request holds a contiguous segment of the buffer.
2. Every event is sent exactly once and cannot be split.
3. A request holds at most $K$ events.
4. The full request size $H + X$ must not exceed $B$ bytes.

Filling every request to the limit is not always the best choice: a few extra bytes may start a new billing block. Find the minimum total cost of sending the whole buffer.

Assume that there is no compression, there are no retries, and the time of sending does not affect the cost.

## Input

The first line contains five integers $n$, $K$, $U$, $H$, $B$.

The second line contains $n$ integers $s_1, s_2, \ldots, s_n$, the event sizes in bytes in buffer order. If $n = 0$, the second line is empty.

## Output

Print a single integer: the minimum total cost in billing units.

If at least one event does not fit into a request even on its own ($H + s_i > B$), print `-1`. For an empty buffer ($n = 0$), print `0`.

## Constraints

- $0 \le n \le 3 \cdot 10^5$
- $1 \le K \le 3 \cdot 10^5$
- $1 \le U \le 10^9$
- $0 \le H \le 10^9$
- $1 \le B \le 10^{15}$
- $1 \le s_i \le 10^9$

The answer and the prefix sums may not fit into a 32-bit type.

## Examples

### Example 1

Input:

```
3 10 10 1 16
8 4 4
```

Output:

```
2
```

Greedy filling puts events $8$ and $4$ into the first request (size $13$, cost $2$) and event $4$ into the second one (cost $1$), for a total of $3$. The optimal way is to send $[8]$ and $[4, 4]$: both requests have size $9$, and the total cost is $2$.

### Example 2

Input:

```
2 5 4 3 10
5 8
```

Output:

```
-1
```

The second event together with the header takes $11 > 10$ bytes.