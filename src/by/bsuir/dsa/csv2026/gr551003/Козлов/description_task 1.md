# Deployment Throughput Regression Search

A high-load payment gateway relies on a continuous delivery (CI/CD) pipeline. Over the course of a day, the engineering team deployed $N$ sequential builds of the transaction authorization service. For each build $i$ ($1 \le i \le N$), the load-testing suite recorded the maximum sustainable throughput $R_i$ (in requests per second, RPS) on a staging environment prior to production rollout.

At the end of the day, an on-call engineer noticed performance degradation in production: throughput dropped below the minimum acceptable threshold $T$ defined by the Service Level Agreement (SLA). Throughout the day, only performance optimizations or neutral changes were merged, except for a single commit that introduced a critical regression (such as lock contention on a shared resource), which remained unfixed in all subsequent builds.

Mathematically, the sequence of recorded throughput values is non-increasing:
$$R_1 \ge R_2 \ge \dots \ge R_N$$

Because running deep profiling and analyzing diffs for every build is computationally expensive, the automated rollback system must identify the **first** build (with the smallest index $i$) where throughput became strictly less than the target threshold $T$.

**Model Assumptions:**
* Measurements $R_i$ are deterministic and free of random noise that would violate the non-increasing property.
* Build indexing is $1$-based.

## Input Format

The first line contains two integers $N$ and $T$ ($1 \le N \le 2 \cdot 10^5$, $1 \le T \le 10^{12}$) — the number of builds deployed during the day and the minimum acceptable SLA throughput threshold.

The second line contains $N$ space-separated integers $R_1, R_2, \dots, R_N$ ($0 \le R_i \le 10^{12}$) — the recorded throughput for each build. It is guaranteed that $R_1 \ge R_2 \ge \dots \ge R_N$.

## Output Format

Print a single integer — the smallest build index $i$ ($1 \le i \le N$) such that $R_i < T$.

If no build violated the SLA threshold (i.e., $R_i \ge T$ for all $i$), print `-1`.