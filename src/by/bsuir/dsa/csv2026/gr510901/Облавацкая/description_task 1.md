# Streaming Smurfing Detection with Event-Time Watermark

## Engineering Context

In a bank's payment processing platform, the real-time anti-fraud service runs on **Apache Flink** and consumes card authorization events from a **Kafka** topic. A common fraud pattern is **smurfing (structuring)**: instead of executing a single large transaction that would immediately trigger a static amount rule, a fraudster splits the spend into a burst of smaller payments from the same card across multiple distinct merchants within a short time window.

In production, events from POS terminals and acquiring gateways arrive in Kafka **out of order** due to network retries and terminal buffering. To preserve window accuracy without retaining state indefinitely, Flink applies a bounded-out-of-orderness **Event-Time Watermark** with allowed lateness $L$: overly delayed events are dropped into a *side output* as *late events*, while accepted events are partitioned via `keyBy(card_id)` into a `KeyedProcessFunction` that maintains a sliding window of width $W$.

A naive implementation that re-scans all previous transactions of a card on every incoming event takes $O(N^2)$ time in the worst case. Under peak banking traffic ($N = 2 \cdot 10^5$ events in an observation batch), this violates authorization latency SLAs ($< 50\text{ ms}$) and triggers cascading *backpressure* in Flink. You are tasked with designing a deterministic streaming algorithm running in $O(N \log N)$ time.

![UML sequence diagram of the Apache Flink streaming anti-fraud pipeline](img/flink_antifraud_pipeline.png)

---

## Formal Problem Statement

You are given the anti-fraud rule parameters: sliding window width $W$, allowed Watermark lateness $L$, cumulative spend threshold $S_{\max}$, and minimum distinct merchant count $K$. The system receives $N$ transactions in Kafka arrival order ($i = 1, 2, \dots, N$). Each transaction is represented by five integers:
$$(\text{tx\_id}_i,\ t_i,\ \text{card\_id}_i,\ \text{merchant\_id}_i,\ \text{amount}_i),$$
where $\text{tx\_id}_i$ is the unique transaction identifier, $t_i$ is the *event-time* in milliseconds, $\text{card\_id}_i$ is the card identifier, $\text{merchant\_id}_i$ is the merchant identifier, and $\text{amount}_i$ is the transaction amount in minor currency units (e.g., cents).

Processing is divided into two strictly defined stages:

### Stage 1. Global Event-Time Watermark Filtering
Events are inspected sequentially in arrival order $i = 1, 2, \dots, N$:
1. The first event ($i = 1$) is always accepted and initializes the global maximum event-time:
   $$\text{maxSeen} = t_1.$$
2. For each subsequent event ($i > 1$):
   - if $t_i < \text{maxSeen} - L$ (strictly less), the event is a **late event**: it is immediately dropped into the *side output*, increments `late_count` by $1$, **does not update** $\text{maxSeen}$, and is excluded from Stage 2;
   - otherwise ($t_i \ge \text{maxSeen} - L$), the event is accepted and the maximum is updated:
     $$\text{maxSeen} \leftarrow \max(\text{maxSeen},\ t_i).$$

### Stage 2. Event-Time Ordering and Per-Card Sliding Windows
All events accepted in Stage 1 are ordered by ascending event-time $t_i$, breaking ties by ascending original arrival index $i$ (stable arrival-order tie-breaking).

An independent sliding window is maintained for each `card_id`. When processing the next accepted event $e = (\text{tx\_id},\ t,\ \text{card},\ \text{merchant},\ \text{amount})$ in the sorted sequence:
1. Append $e$ to the sliding window of card $\text{card}$.
2. Evict from the window of card $\text{card}$ all previously added events $x$ with $x.t < t - W$ (the window $[t - W,\ t]$ is **inclusive** on both ends).
3. Compute the current cumulative sum $\text{windowSum}$ and the number of distinct merchants $\text{distinctMerchants}$ among the events currently in the window of card $\text{card}$.
4. If both conditions hold simultaneously:
   $$\text{windowSum} \ge S_{\max} \quad \text{and} \quad \text{distinctMerchants} \ge K,$$
   emit a fraud alert for transaction $e$ (append $\text{tx\_id}$ to the output).

### Explicit Model Assumptions
- **Monitoring mode:** triggering an alert does not block the card; the alerted transaction remains inside the sliding window and continues to contribute to subsequent checks for that card.
- **Boundary equalities:** an event with $t_i = \text{maxSeen} - L$ is **accepted** (not late); a transaction with timestamp $x.t = t - W$ **remains** inside the window.

---

## Input Format

The first line contains five space-separated integers:
$$N \quad W \quad L \quad S_{\max} \quad K.$$

The next $N$ lines describe the transactions in arrival order. Each line contains five space-separated integers:
$$\text{tx\_id}_i \quad t_i \quad \text{card\_id}_i \quad \text{merchant\_id}_i \quad \text{amount}_i.$$

---

## Output Format

On the first line, print two space-separated integers:
$$\text{late\_count} \quad \text{alert\_count},$$
where $\text{late\_count}$ is the number of late events dropped in Stage 1, and $\text{alert\_count}$ is the total number of generated fraud alerts.

On the second line, print the $\text{alert\_count}$ space-separated $\text{tx\_id}$ values of the alerted transactions in Stage 2 processing order (sorted by $(t_i,\ i)$). If $\text{alert\_count} = 0$, print `NONE` on the second line.

---

## Constraints

- $1 \le N \le 2 \cdot 10^5$
- $0 \le W \le 10^9$
- $0 \le L \le 10^9$
- $1 \le S_{\max} \le 10^{15}$
- $1 \le K \le N$
- $1 \le \text{tx\_id}_i \le 10^9$ (all $\text{tx\_id}_i$ are pairwise distinct)
- $0 \le t_i \le 10^{12}$
- $1 \le \text{card\_id}_i,\ \text{merchant\_id}_i \le 10^9$
- $1 \le \text{amount}_i \le 10^9$

> **Note:** values of $t_i$, $S_{\max}$, and $\text{windowSum}$ can exceed $2^{31} - 1$. Use a 64-bit signed integer type (`long` / `int64`).

---

## Example

### Input
```text
8 60000 10000 100000 3
101 100000 1 10 40000
102 120000 1 10 30000
103 115000 1 20 35000
104 105000 1 30 50000
105 140000 2 30 120000
106 150000 1 30 10000
107 170000 1 40 20000
108 175000 1 50 45000
```

### Output
```text
1 2
106 108
```

### Example Walkthrough

Rule parameters: window $W = 60000\text{ ms}$, allowed lateness $L = 10000\text{ ms}$, sum threshold $S_{\max} = 100000$, minimum distinct merchants $K = 3$.

**Stage 1 (Watermark filtering):**
- `101` ($t = 100000$): first event, accepted ($\text{maxSeen} = 100000$).
- `102` ($t = 120000$): $120000 \ge 100000 - 10000$, accepted ($\text{maxSeen} = 120000$).
- `103` ($t = 115000$): $115000 \ge 120000 - 10000 = 110000$, accepted ($\text{maxSeen} = 120000$).
- `104` ($t = 105000$): $105000 < 120000 - 10000 = 110000$ — **late event**, dropped (`late_count = 1`).
- Events `105` ($140000$), `106` ($150000$), `107` ($170000$), and `108` ($175000$) are accepted in turn.

**Stage 2 (processing in $(t_i,\ i)$ order):**
1. `101` (card `1`, $t = 100000$, merchant `10`, amount `40000`): window `[101]`, $\text{windowSum} = 40000$, $\text{distinct} = 1$ — no alert.
2. `103` (card `1`, $t = 115000$, merchant `20`, amount `35000`): window `[101, 103]`, $\text{windowSum} = 75000$, $\text{distinct} = 2$ — no alert.
3. `102` (card `1`, $t = 120000$, merchant `10`, amount `30000`): window `[101, 103, 102]`, $\text{windowSum} = 105000 \ge 100000$, but $\text{distinct} = 2 < 3$ (merchant `10` is already in the window) — no alert.
4. `105` (card `2`, $t = 140000$, merchant `30`, amount `120000`): card `2` state is isolated from card `1`, $\text{distinct} = 1 < 3$ — no alert.
5. `106` (card `1`, $t = 150000$, merchant `30`, amount `10000`): left boundary is $150000 - 60000 = 90000$, so `101` stays; window `[101, 103, 102, 106]`, $\text{windowSum} = 115000 \ge 100000$, $\text{distinct} = 3 \ge 3$ ($\{10, 20, 30\}$) — **alert `106`**.
6. `107` (card `1`, $t = 170000$, merchant `40`, amount `20000`): left boundary is $170000 - 60000 = 110000$, so `101` ($t = 100000$) is evicted; window `[103, 102, 106, 107]`, $\text{windowSum} = 95000 < 100000$ — no alert.
7. `108` (card `1`, $t = 175000$, merchant `50`, amount `45000`): left boundary is $175000 - 60000 = 115000$, so `103` ($t = 115000$) **stays** in the window (inclusive boundary); window `[103, 102, 106, 107, 108]`, $\text{windowSum} = 140000 \ge 100000$, $\text{distinct} = 5 \ge 3$ — **alert `108`**.