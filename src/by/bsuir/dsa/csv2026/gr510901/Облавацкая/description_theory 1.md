# Brief Theory: Streaming Sliding Windows and Event-Time Watermarks

## 1. Core Model (Apache Flink Event-Time)

Distributed stream processors distinguish between processing time (when a worker reads an event) and event time ($t_i$ — when the payment actually occurred on the terminal). Because network retries and gateway buffers introduce variable latency, Kafka arrival order does not necessarily match chronological $t_i$ order.

A Bounded-Out-of-Orderness Watermark maintains a monotonic time-progress boundary:
$$W_{\text{mark}}(i) = \max_{1 \le j \le i,\ j \notin \text{Late}} t_j - L.$$
Event $i$ is dropped as *late* whenever $t_i < W_{\text{mark}}(i - 1)$. In a real Flink job, this prevents unbounded state growth in ValueState / ListState (RocksDB). Accepted events are partitioned by card_id (keyBy), and each key evaluates its own sliding window $[t - W,\ t]$.

---

## 2. Invariant and Proof of Correctness

Let $A \subseteq \{1, \dots, N\}$ be the set of events accepted in Stage 1, sorted by $(t_i,\ i)$.

### Ordering Correctness
After sorting, the subsequence of events belonging to any fixed card_id is non-decreasing in $t$. Therefore, whenever event $e$ with timestamp $t$ is processed:
- the card's ArrayDeque already contains all previously processed events of that card with $x.t \le t$;
- appending $e$ to the tail keeps the deque sorted in non-decreasing order of `event_time`.

### Sliding Window Invariant
For each card, we maintain:
1. A double-ended queue window (ArrayDeque<Event>) holding all processed events of that card whose timestamps lie in $[t_{\text{cur}} - W,\ t_{\text{cur}}]$.
2. The running sum $\text{windowSum} = \sum_{x \in \text{window}} x.\text{amount}$ (stored in 64-bit long).
3. A reference-counted map merchantCounts: merchant_id -> count inside the current window.

When a new event $e$ at timestamp $t$ arrives:
- append $e$ to the back of window, add $e.\text{amount}$ to windowSum, and increment merchantCounts[e.merchant];
- since $t \ge t_{\text{prev}}$, the left boundary $t - W$ is monotonically non-decreasing. Because window is sorted by $x.t$, all expired elements ($x.t < t - W$) form a contiguous prefix at the front of window. The loop while (peekFirst().eventTime < t - W) removes all and only the expired events;
- the number of distinct merchants in the window equals merchantCounts.size(), because a key is removed as soon as its reference count drops to $0$.

---

## 3. Complexity Analysis

Let $N$ be the total number of input events and $M = |A| \le N$ be the number of accepted events.

- Time Complexity:
  1. Stage 1 (Watermark filtering): one linear pass in $O(N)$.
  2. Stage 2 (event-time sorting): Java's Arrays.sort(Object[]) uses TimSort, guaranteeing $O(M \log M) \subseteq O(N \log N)$ worst-case time (and adapting to nearly-sorted Kafka streams in $O(N)$).
  3. Stage 3 (sliding windows): each of the $M$ accepted events is pushed onto its card's ArrayDeque exactly once and popped at most once over the entire run. Both ArrayDeque and HashMap operations take $O(1)$ amortized time. Total Stage 3 time is $O(N)$.
  - Overall Time: $O(N \log N)$.

- Space Complexity:
  - The accepted-event array, all card deques, and all merchant count maps store at most $M \le N$ active entries simultaneously.
  - Overall Space: $O(N)$.

---

## 4. Common Implementation Pitfalls

1. 32-bit Integer Overflow: timestamps $t_i \le 10^{12}$ and window sums (up to $2 \cdot 10^5 \cdot 10^9 = 2 \cdot 10^{14}$) overflow int32. Always use 64-bit long.
2. Using a `HashSet` instead of reference counts: if two transactions from the same merchant $m$ are inside the window and the older one expires, removing $m$ from a HashSet would incorrectly undercount distinct merchants. Use HashMap<Integer, Integer> reference counting.
3. Unstable tie-breaking on equal timestamps: omitting arrivalIdx as the secondary sort key can reorder simultaneous transactions and change the emitted alert list.
4. Slow I/O: for $N = 2 \cdot 10^5$ there are $10^6$ integers to parse; java.util.Scanner is too slow, so a buffered byte-level reader should be used.