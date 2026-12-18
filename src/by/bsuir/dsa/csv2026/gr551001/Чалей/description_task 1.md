# Callback Budget and DSP Graph Degradation

In a low-latency audio engine, processing of a single audio callback is described by a directed acyclic graph (DAG) of `N` DSP nodes. Nodes are filters, equalizers, convolution reverbs, dynamics processors, and mix buses. Edges define dependencies: if there is an edge `u -> v`, then node `v` cannot start until node `u` finishes.

Nodes lying on the same directed path are executed sequentially. Independent branches may run in parallel. Therefore, the execution time of one callback equals the length of the **critical path** — the maximum sum of node execution times over all directed paths in the graph.

## Node Parameters

For each node `i` (`0 <= i < N`), the following are given:

- `t_i` — base execution time in microseconds (`1 <= t_i <= 10^9`);
- `d_i` — time gain per simplification step (`0 <= d_i <= 10^9`);
- `k_i` — maximum allowed number of simplification steps (`0 <= k_i <= 100`);
- `s_i` — degradation penalty coefficient (`0 <= s_i <= 10^6`).

For node `i`, an integer number of simplification steps `x_i` is chosen, `0 <= x_i <= k_i`. After the choice:

- the node execution time is
  `time_i(x_i) = max(1, t_i - x_i * d_i)`;
- the node degradation penalty is
  `penalty_i(x_i) = s_i * x_i^2`.

## Penalty Limit

An integer `P >= 0` is given. A choice `x = (x_0, ..., x_{N-1})` is called **P-feasible by penalty** if for every node `i`,

`penalty_i(x_i) <= P`.

That is, `P` is the maximum allowed penalty **per node**, not the total penalty over all nodes.

## Callback Budget

A callback budget `B` microseconds is given (`1 <= B <= 10^12`). A choice `x` is called **feasible** if it is P-feasible by penalty and for **every** directed path `v_0 -> v_1 -> ... -> v_r` in the graph,

`time_{v_0}(x_{v_0}) + time_{v_1}(x_{v_1}) + ... + time_{v_r}(x_{v_r}) <= B`.

In other words, the critical path of the graph under choice `x` does not exceed `B`.

## Task

Find the minimum integer `P >= 0` such that a feasible choice `x` exists.

## Input Guarantees

- The graph contains no directed cycles.
- For every valid input, there exists at least one feasible choice `x` for a sufficiently large `P`. The answer is guaranteed to be finite.

## Input Format

The first line contains three integers: `N`, `M`, `B` — the number of DSP nodes, the number of directed edges, and the callback budget in microseconds.

The next `N` lines contain four integers for each node `i` (`0 <= i < N`): `t_i`, `d_i`, `k_i`, `s_i`.

The next `M` lines contain pairs of integers `u`, `v` (`0 <= u, v < N`, `u != v`) — a directed edge from `u` to `v`. The graph is guaranteed to be acyclic.

## Output Format

Output a single integer — the minimum possible `P` for which a feasible choice `x` exists.

## Constraints

- `1 <= N <= 2000`
- `0 <= M <= 5000`
- `1 <= B <= 10^12`
- `1 <= t_i <= 10^9`
- `0 <= d_i <= 10^9`
- `0 <= k_i <= 100`
- `0 <= s_i <= 10^6`
- Time limit: `2.0` s; memory limit: `256` MB.
- All computations and output must use 64-bit integers (`long long` / `int64_t`).