# Latency Percentile Calculation on Arbitrary SLA Windows

## Engineering Context

In high-load backend services, user experience is monitored against a Service Level Agreement (**SLA**). For every processed HTTP request, the monitoring system records its **latency** — the time taken to generate a response, measured in microseconds.

Evaluating performance using the arithmetic mean of response times is often misleading: if $99\%$ of requests complete in $10\text{ ms}$, while $1\%$ stall for $10\,000\text{ ms}$ due to database locks or garbage collector pauses, the average latency still looks acceptable even though a subset of users experiences severe delays (**tail latency**). For this reason, production systems rely on **percentiles** (such as $p50$, $p95$, and $p99$).

During an incident investigation, an on-call engineer inspects an already recorded historical log of $N$ consecutive HTTP requests. To pinpoint the exact moment of degradation (for example, comparing service behavior before and after a release rollout), the analytics dashboard issues $Q$ queries: for an arbitrary contiguous slice of the log $[L, R]$, it must instantly compute the exact $P$-th latency percentile.

Percentiles are not an additive metric: you cannot compute the exact $p99$ over a large window by combining precomputed percentiles of its sub-intervals. As the log size and query volume scale up to $N, Q \le 2 \cdot 10^5$, a naive approach (copying the subarray $[L, R]$ and sorting it in $O(N \log N)$ per query) requires $O(Q \cdot N \log N)$ operations, causing the diagnostic service to time out. You need to implement a data structure capable of answering these queries in sublinear time with respect to $N$ while staying within strict memory limits.

## Formal Problem Statement

You are given an immutable array of $N$ non-negative integers $a_1, a_2, \dots, a_N$, where $a_i$ is the response latency of the $i$-th HTTP request in microseconds (requests are $1$-indexed in chronological order of arrival).

You must process $Q$ independent queries. Each query is given by a triple of integers $(L, R, P)$:

* $[L, R]$ — a contiguous subsegment of the log ($1 \le L \le R \le N$);
* $P$ — the requested integer percentile ($1 \le P \le 100$).

To compute the $P$-th percentile on the segment $[L, R]$, use the standard **nearest-rank method**:

1. Let $m = R - L + 1$ be the number of requests in the window $[L, R]$.
2. Consider the multiset of elements $a_L, a_{L+1}, \dots, a_R$ and sort it in non-decreasing order:

   $$
   b_1 \le b_2 \le \dots \le b_m.
   $$

3. Determine the $1$-based rank $k$ ($1 \le k \le m$) using the formula:

   $$
   k = \left\lceil \frac{P \cdot m}{100} \right\rceil.
   $$

   In exact integer arithmetic, this is equivalent to:

   $$
   k = \left\lfloor \frac{P \cdot m + 99}{100} \right\rfloor.
   $$

4. The answer to the query is the value $b_k$.

**Assumptions:**

* The log is completely finalized before query processing begins (no new records are appended and existing records are never modified).
* Duplicate latency values are treated as distinct elements and retain their multiplicity when sorted.
* Using floating-point arithmetic to calculate the index $k$ is discouraged to avoid rounding errors; use the integer formula instead.